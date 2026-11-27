import com.fasterxml.jackson.databind.ObjectMapper;
import com.fitness.dto.ScoreRawDTO;
import com.fitness.service.ScoreCalculator;
import com.fitness.service.ScoreResult;
import com.fitness.service.impl.FitnessStandardServiceImpl;

import java.io.PrintWriter;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 临时工具（不纳入交付）：
 * 用项目评分引擎按 fitness-standard-2014.json 重算 60 条初始化成绩，
 * 写回数据库，并输出可粘贴进 fitness_init_data.sql 的 UPDATE 语句。
 */
public class RecalcInit {

    public static void main(String[] args) throws Exception {
        String url = args[0];
        String user = args[1];
        String password = args[2];
        String outFile = args[3];

        FitnessStandardServiceImpl standard = new FitnessStandardServiceImpl(new ObjectMapper(), null);
        standard.init();
        ScoreCalculator calculator = new ScoreCalculator(standard);

        List<String> updates = new ArrayList<>();
        Map<String, Integer> levelCount = new LinkedHashMap<>();
        int mismatches = 0;
        try (Connection conn = DriverManager.getConnection(url, user, password);
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT id, student_no, school_year, gender, grade, height, weight,"
                     + " vital_capacity, run_50m, standing_jump, sit_reach, strength_value, endurance_run,"
                     + " bmi_score, vital_score, run50_score, jump_score, sit_reach_score, strength_score,"
                     + " endurance_score, total_score, grade_level"
                     + " FROM t_fitness_record ORDER BY id");
             PreparedStatement ps = conn.prepareStatement("UPDATE t_fitness_record SET bmi=?, bmi_score=?,"
                     + " vital_score=?, run50_score=?, jump_score=?, sit_reach_score=?, strength_score=?,"
                     + " endurance_score=?, endurance_seconds=?, total_score=?, grade_level=? WHERE id=?")) {
            while (rs.next()) {
                long id = rs.getLong("id");
                String studentNo = rs.getString("student_no");
                String schoolYear = rs.getString("school_year");

                ScoreRawDTO raw = new ScoreRawDTO();
                raw.setHeight(rs.getBigDecimal("height"));
                raw.setWeight(rs.getBigDecimal("weight"));
                raw.setVitalCapacity(rs.getInt("vital_capacity"));
                raw.setRun50m(rs.getBigDecimal("run_50m"));
                raw.setStandingJump(rs.getInt("standing_jump"));
                raw.setSitReach(rs.getBigDecimal("sit_reach"));
                raw.setStrengthValue(rs.getInt("strength_value"));
                raw.setEnduranceRun(rs.getString("endurance_run"));

                ScoreResult r = calculator.calculate(rs.getInt("gender"), rs.getString("grade"), raw);
                if (differs(rs.getInt("bmi_score"), r.getBmiScore())
                        || differs(rs.getInt("vital_score"), r.getVitalScore())
                        || differs(rs.getInt("run50_score"), r.getRun50Score())
                        || differs(rs.getInt("jump_score"), r.getJumpScore())
                        || differs(rs.getInt("sit_reach_score"), r.getSitReachScore())
                        || differs(rs.getInt("strength_score"), r.getStrengthScore())
                        || differs(rs.getInt("endurance_score"), r.getEnduranceScore())
                        || rs.getBigDecimal("total_score").compareTo(r.getTotalScore()) != 0
                        || !rs.getString("grade_level").equals(r.getGradeLevel())) {
                    mismatches++;
                }
                ps.setBigDecimal(1, r.getBmi());
                ps.setInt(2, r.getBmiScore());
                ps.setInt(3, r.getVitalScore());
                ps.setInt(4, r.getRun50Score());
                ps.setInt(5, r.getJumpScore());
                ps.setInt(6, r.getSitReachScore());
                ps.setInt(7, r.getStrengthScore());
                ps.setInt(8, r.getEnduranceScore());
                ps.setInt(9, r.getEnduranceSeconds());
                ps.setBigDecimal(10, r.getTotalScore());
                ps.setString(11, r.getGradeLevel());
                ps.setLong(12, id);
                ps.executeUpdate();

                levelCount.merge(r.getGradeLevel(), 1, Integer::sum);
                updates.add(String.format("UPDATE t_fitness_record SET bmi=%s, bmi_score=%d, vital_score=%d,"
                                + " run50_score=%d, jump_score=%d, sit_reach_score=%d, strength_score=%d,"
                                + " endurance_score=%d, endurance_seconds=%d, total_score=%s, grade_level='%s'"
                                + " WHERE student_no='%s' AND school_year='%s';",
                        r.getBmi(), r.getBmiScore(), r.getVitalScore(), r.getRun50Score(), r.getJumpScore(),
                        r.getSitReachScore(), r.getStrengthScore(), r.getEnduranceScore(),
                        r.getEnduranceSeconds(), r.getTotalScore(), r.getGradeLevel(), studentNo, schoolYear));
            }
        }

        try (PrintWriter out = new PrintWriter(new java.io.OutputStreamWriter(
                new java.io.FileOutputStream(outFile), java.nio.charset.StandardCharsets.UTF_8))) {
            out.println("-- 按 fitness-standard-2014.json 由评分引擎重算的初始化成绩（保证与接口录入结果一致）");
            for (String sql : updates) {
                out.println(sql);
            }
        }
        System.out.println("updated=" + updates.size() + " mismatches=" + mismatches + " distribution=" + levelCount);
    }

    private static boolean differs(Integer oldValue, Integer newValue) {
        return oldValue == null || newValue == null || !oldValue.equals(newValue);
    }
}
