import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileOutputStream;

/**
 * 临时工具：生成成绩导入测试用 xlsx（不纳入交付）。
 * 第 2 行为合法数据；第 3 行耐力跑秒数越界（3:75）；第 4 行合法数据。
 */
public class MakeXlsx {
    public static void main(String[] args) throws Exception {
        String path = args[0];
        try (XSSFWorkbook wb = new XSSFWorkbook()) {
            Sheet sheet = wb.createSheet("成绩");
            String[] headers = {"学号", "姓名", "学年", "学期", "测试日期", "身高(cm)", "体重(kg)",
                    "肺活量(ml)", "50米跑(秒)", "立定跳远(cm)", "坐位体前屈(cm)", "力量", "耐力跑(mm:ss)"};
            Row h = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                h.createCell(i).setCellValue(headers[i]);
            }
            String[][] rows = {
                    {"2023005", "学生05", "2027-2028", "1", "2026-11-20", "176", "70", "4800", "7.2", "250", "18", "12", "3:50"},
                    {"2023006", "学生06", "2027-2028", "1", "2026-11-20", "162", "52", "3200", "8.9", "190", "21", "30", "3:75"},
                    {"2023007", "学生07", "2027-2028", "1", "2026-11-20", "180", "75", "5200", "6.8", "270", "22", "16", "3:40"}
            };
            boolean clean = args.length > 1 && "clean".equals(args[1]);
            for (int r = 0; r < rows.length; r++) {
                if (clean && r == 1) {
                    continue;
                }
                Row row = sheet.createRow(clean && r > 1 ? r : r + 1);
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
