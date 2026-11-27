package com.fitness.util;

import com.fitness.common.BusinessException;

import java.util.regex.Pattern;

/**
 * 耐力跑 mm:ss 时间格式工具。
 * 严格规则：^\\d{1,2}:\\d{2}$，分钟 ≤30，秒 ≤59。
 */
public final class TimeFormatUtil {

    private static final Pattern MM_SS = Pattern.compile("^\\d{1,2}:\\d{2}$");

    private TimeFormatUtil() {
    }

    /**
     * 严格解析 mm:ss → 总秒数。
     *
     * @throws BusinessException 格式不合法（分钟>30、秒>59、纯数字、空串等）
     */
    public static int parseToSeconds(String text) {
        if (text == null) {
            throw new BusinessException("格式应为 mm:ss，且分钟≤30、秒≤59");
        }
        String value = text.trim();
        if (!MM_SS.matcher(value).matches()) {
            throw new BusinessException("格式应为 mm:ss，且分钟≤30、秒≤59");
        }
        String[] parts = value.split(":");
        int minutes = Integer.parseInt(parts[0]);
        int seconds = Integer.parseInt(parts[1]);
        if (minutes > 30 || seconds > 59) {
            throw new BusinessException("格式应为 mm:ss，且分钟≤30、秒≤59");
        }
        return minutes * 60 + seconds;
    }

    /**
     * 总秒数 → mm:ss
     */
    public static String format(int seconds) {
        return String.format("%d:%02d", seconds / 60, seconds % 60);
    }
}
