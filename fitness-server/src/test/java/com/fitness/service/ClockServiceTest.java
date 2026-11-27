package com.fitness.service;

import com.fitness.common.BusinessException;
import com.fitness.dto.ClockDTO;
import com.fitness.entity.ActionPlan;
import com.fitness.entity.ClockRecord;
import com.fitness.mapper.ActionPlanMapper;
import com.fitness.mapper.ClockRecordMapper;
import com.fitness.mapper.StudentMapper;
import com.fitness.service.impl.ClockServiceImpl;
import com.fitness.vo.ClockRecordVO;
import com.fitness.vo.ClockStatVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 打卡单元测试：并发/重复只落 1 条（Redis SETNX + 唯一索引）
 */
@ExtendWith(MockitoExtension.class)
class ClockServiceTest {

    @Mock
    private ClockRecordMapper clockRecordMapper;
    @Mock
    private StudentMapper studentMapper;
    @Mock
    private ActionPlanMapper actionPlanMapper;
    @Mock
    private StringRedisTemplate redisTemplate;
    @Mock
    private ValueOperations<String, String> valueOperations;

    private ClockService clockService;

    @BeforeEach
    void setUp() {
        clockService = new ClockServiceImpl(clockRecordMapper, studentMapper, actionPlanMapper, redisTemplate);
    }

    @Test
    void repeatedSubmitShouldBeBlockedByRedisLock() {
        when(actionPlanMapper.selectById(1L)).thenReturn(plan());
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.setIfAbsent(anyString(), anyString(), any(Duration.class))).thenReturn(false);

        BusinessException e = assertThrows(BusinessException.class,
                () -> clockService.clock(1L, dto(LocalDate.now())));

        assertTrue(e.getMessage().contains("重复提交"));
        verify(clockRecordMapper, never()).insert(any(ClockRecord.class));
    }

    @Test
    void duplicateKeyShouldBeConvertedToBusinessError() {
        when(actionPlanMapper.selectById(1L)).thenReturn(plan());
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.setIfAbsent(anyString(), anyString(), any(Duration.class))).thenReturn(true);
        when(clockRecordMapper.insert(any(ClockRecord.class))).thenThrow(new DuplicateKeyException("uk_student_plan_date"));

        BusinessException e = assertThrows(BusinessException.class,
                () -> clockService.clock(1L, dto(LocalDate.now())));

        assertTrue(e.getMessage().contains("已打卡"));
        // 失败后必须释放锁，避免后续正常请求被误拦截
        verify(redisTemplate).delete(anyString());
    }

    @Test
    void firstClockShouldInsertOnceAndReleaseLock() {
        when(actionPlanMapper.selectById(1L)).thenReturn(plan());
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.setIfAbsent(anyString(), anyString(), any(Duration.class))).thenReturn(true);
        when(clockRecordMapper.insert(any(ClockRecord.class))).thenReturn(1);

        ClockRecordVO vo = clockService.clock(1L, dto(LocalDate.now()));

        assertEquals(1L, vo.getPlanId());
        assertEquals("耐力跑提升计划", vo.getPlanTitle());
        verify(clockRecordMapper).insert(any(ClockRecord.class));
        verify(redisTemplate).delete(anyString());
    }

    @Test
    void continuousDaysShouldCountBackwardsFromToday() {
        LocalDate today = LocalDate.now();
        when(clockRecordMapper.selectList(any())).thenReturn(List.of(
                record(today),
                record(today.minusDays(1)),
                record(today.minusDays(2)),
                record(today.minusDays(4))));

        ClockStatVO stat = clockService.stat(1L);

        assertEquals(4, stat.getTotalDays());
        assertEquals(4, stat.getTotalCount());
        assertEquals(3, stat.getContinuousDays());
        assertEquals(today, stat.getLastClockDate());
    }

    private ClockDTO dto(LocalDate date) {
        ClockDTO dto = new ClockDTO();
        dto.setPlanId(1L);
        dto.setClockDate(date);
        dto.setDuration(30);
        dto.setFeeling(2);
        dto.setContent("慢跑 30 分钟");
        return dto;
    }

    private ActionPlan plan() {
        ActionPlan plan = new ActionPlan();
        plan.setId(1L);
        plan.setTitle("耐力跑提升计划");
        plan.setStatus(1);
        return plan;
    }

    private ClockRecord record(LocalDate date) {
        ClockRecord record = new ClockRecord();
        record.setStudentId(1L);
        record.setPlanId(1L);
        record.setClockDate(date);
        record.setDuration(30);
        return record;
    }
}
