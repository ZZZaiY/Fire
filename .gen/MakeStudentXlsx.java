import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileOutputStream;

/**
 * 临时工具：生成学生导入测试用 xlsx（不纳入交付）。
 * 第 2、5 行合法；第 3 行性别非法；第 4 行学号与库中已有学生重复。
 */
public class MakeStudentXlsx {
    public static void main(String[] args) throws Exception {
        String path = args[0];
        try (XSSFWorkbook wb = new XSSFWorkbook()) {
            Sheet sheet = wb.createSheet("学生");
            String[] headers = {"学号", "姓名", "性别（男/女）", "年级（大一~大四）", "班级", "学院"};
            Row h = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                h.createCell(i).setCellValue(headers[i]);
            }
            String[][] rows = {
                    {"2099101", "导入学生A", "男", "大一", "计科2401", "计算机学院"},
                    {"2099102", "导入学生B", "未知", "大一", "计科2401", "计算机学院"},
                    {"2023001", "学生01", "男", "大二", "计科2301", "计算机学院"},
                    {"2099103", "导入学生C", "女", "大三", "软件2402", "软件学院"}
            };
            for (int r = 0; r < rows.length; r++) {
                Row row = sheet.createRow(r + 1);
                for (int c = 0; c < rows[r].length; c++) {
                    row.createCell(c).setCellValue(rows[r][c]);
                }
            }
            try (FileOutputStream out = new FileOutputStream(path)) {
                wb.write(out);
            }
        }
        System.out.println("written " + path);
    }
}
