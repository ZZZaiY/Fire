package com.fitness.service;

import com.fitness.common.PageResult;
import com.fitness.dto.ScoreQueryDTO;
import com.fitness.dto.ScoreSaveDTO;
import com.fitness.vo.FitnessRecordVO;
import com.fitness.vo.ImportResultVO;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.multipart.MultipartFile;

/**
 * 教师端成绩管理服务（#22–#28）
 */
public interface ScoreManageService {

    PageResult<FitnessRecordVO> pageScores(ScoreQueryDTO query);

    FitnessRecordVO save(ScoreSaveDTO dto);

    FitnessRecordVO update(Long id, ScoreSaveDTO dto);

    void delete(Long id);

    void downloadTemplate(HttpServletResponse response);

    ImportResultVO importScores(MultipartFile file);

    void exportScores(ScoreQueryDTO query, HttpServletResponse response);
}
