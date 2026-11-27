package com.fitness.service;

import com.fitness.common.PageResult;
import com.fitness.dto.StudentDTO;
import com.fitness.dto.StudentQueryDTO;
import com.fitness.vo.ImportResultVO;
import com.fitness.vo.StudentVO;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.multipart.MultipartFile;

/**
 * 教师端学生管理（接口 #16–#21）
 */
public interface StudentAdminService {

    /** #16 学生列表（分页 + 关键字/班级/年级筛选） */
    PageResult<StudentVO> page(StudentQueryDTO query);

    /** #17 新增学生 */
    StudentVO create(StudentDTO dto);

    /** #18 修改学生（不改历史成绩快照） */
    StudentVO update(Long id, StudentDTO dto);

    /** #19 删除学生（存在成绩/打卡数据时拒绝） */
    void delete(Long id);

    /** #20 下载学生导入模板 */
    void downloadTemplate(HttpServletResponse response);

    /** #21 Excel 导入学生（错误行收集后继续，合法行正常入库） */
    ImportResultVO importStudents(MultipartFile file);
}
