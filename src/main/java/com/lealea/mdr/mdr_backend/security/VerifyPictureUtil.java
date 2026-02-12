package com.lealea.mdr.mdr_backend.security;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.util.Random;

public class VerifyPictureUtil {

    // 字符数量
    private static final Integer SIZE = 4;
    // 干擾線數量
    private final int LINES;
    // 寬度
    private final int WIDTH;
    // 高度
    private final int HEIGHT;
    // 字體大小
    private final int FONT_SIZE;
    // 字體傾斜
    private final boolean TILT;

    private final Color BACKGROUND_COLOR;

    /**
     * 初始化
     *
     * @param builder
     */
    private VerifyPictureUtil(Builder builder) {
        LINES = builder.lines;
        WIDTH = builder.width;
        HEIGHT = builder.height;
        FONT_SIZE = builder.fontSize;
        TILT = builder.tilt;
        BACKGROUND_COLOR = builder.backgroundColor;
    }

    /**
     * 實例化
     *
     * @return
     */
    public static Builder newBuilder() {
        return new Builder();
    }

    /**
     * @return 生成随机验证码及图片
     *         Object[0]：验证码字符串；
     *         Object[1]：验证码图片。
     */
    public Object[] createImage(String verifyCode) {
        StringBuffer sb = new StringBuffer();
        // 創建空白圖片
        BufferedImage image = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphic = image.createGraphics();
        graphic.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        graphic.setColor(BACKGROUND_COLOR);
        graphic.fillRect(0, 0, WIDTH, HEIGHT);
        Random ran = new Random();

        // 計算每個字符占的寬度，這裡預留一個字符的位置用於左右邊距
        int codeWidth = WIDTH / (verifyCode.length() + 1);
        // 字符的y軸座標
        int y = HEIGHT * 3 / 4;

        for (int i = 0; i < verifyCode.length(); i++) {
            graphic.setColor(getRandomColor());
            Font font = new Font(null, Font.BOLD + Font.ITALIC, FONT_SIZE);

            if (TILT) {
                // 隨機倾角度 -30到30度之间
                int theta = ran.nextInt(30);
                // 隨機倾斜方向 左或者右
                theta = (ran.nextBoolean() == true) ? theta : -theta;
                AffineTransform affineTransform = new AffineTransform();
                affineTransform.rotate(Math.toRadians(theta), 0, 0);
                font = font.deriveFont(affineTransform);
            }
            graphic.setFont(font);

            // 計算當前字符繪製的x軸座標
            int x = (i * codeWidth) + (codeWidth / 2);
            String code = String.valueOf(verifyCode.charAt(i));
            graphic.drawString(code, x, y);
            sb.append(code);
        }

        for (int i = 0; i < LINES; i++) {
            graphic.setColor(getRandomColor());
            graphic.drawLine(ran.nextInt(WIDTH), ran.nextInt(HEIGHT), ran.nextInt(WIDTH), ran.nextInt(HEIGHT));
        }
        // 返回驗證碼和圖片
        return new Object[] { sb.toString(), image };
    }

    private Color getRandomColor() {
        Random ran = new Random();
        Color color = new Color(ran.nextInt(256), ran.nextInt(256), ran.nextInt(256));
        return color;
    }

    public static class Builder {
        // 干擾線數量
        private int lines = 10;
        // 寬度
        private int width = 80;
        // 高度
        private int height = 35;
        // 字體大小
        private int fontSize = 25;
        // 字體傾斜
        private boolean tilt = true;
        // 背景顏色
        private Color backgroundColor = Color.LIGHT_GRAY;

        public Builder setLines(int lines) {
            this.lines = lines;
            return this;
        }

        public Builder setWidth(int width) {
            this.width = width;
            return this;
        }

        public Builder setHeight(int height) {
            this.height = height;
            return this;
        }

        public Builder setFontSize(int fontSize) {
            this.fontSize = fontSize;
            return this;
        }

        public Builder setTilt(boolean tilt) {
            this.tilt = tilt;
            return this;
        }

        public Builder setBackgroundColor(Color backgroundColor) {
            this.backgroundColor = backgroundColor;
            return this;
        }

        public VerifyPictureUtil build() {
            return new VerifyPictureUtil(this);
        }
    }

    // 默認驗證碼字符
    private static final char[] chars = {
            '1', '2', '3', '4', '5', '6', '7', '8', '9',
            'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i', 'j', 'k', 'm', 'n', 'p', 'q', 'r', 's', 't', 'u',
            'v', 'w', 'x', 'y', 'z'
            // 'A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'J', 'K', 'L', 'M', 'N', 'P', 'Q', 'R', 'S', 'T', 'U',
            // 'V', 'W', 'X', 'Y', 'Z' 
        };

    public static String generateVerifyCode() {
        StringBuffer sb1 = new StringBuffer();
        for (int i = 0; i < SIZE; i++) {
            Random random = new Random();
            int n = random.nextInt(chars.length);
            String randomChar = String.valueOf(chars[n]);
            sb1.append(randomChar);
        }
        return sb1.toString();
    }
}
