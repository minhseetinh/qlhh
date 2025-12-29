package util;

import java.math.BigDecimal;
import java.util.regex.Pattern;

public class ValidationUtil {
    
    private static final Pattern EMAIL_PATTERN = 
        Pattern.compile("^[A-Za-z0-9+_.-]+@(.+)$");
    
    private static final Pattern PHONE_PATTERN = 
        Pattern.compile("^[0-9]{10,11}$");
    
    public static boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        return EMAIL_PATTERN.matcher(email).matches();
    }
    
    public static boolean isValidPhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return false;
        }
        String cleanPhone = phone.replaceAll("[\\s-]", "");
        return PHONE_PATTERN.matcher(cleanPhone).matches();
    }
    
    public static boolean isNotEmpty(String value) {
        return value != null && !value.trim().isEmpty();
    }
    
    public static boolean isPositive(BigDecimal value) {
        return value != null && value.compareTo(BigDecimal.ZERO) > 0;
    }
    
    public static boolean isPositiveInteger(int value) {
        return value > 0;
    }
    
    public static boolean isNonNegative(int value) {
        return value >= 0;
    }
    
    public static boolean isValidSKU(String sku) {
        if (sku == null || sku.trim().isEmpty()) {
            return false;
        }
        return sku.matches("^[A-Za-z0-9-_]{3,20}$");
    }
    
    public static String getEmailError(String email) {
        if (!isNotEmpty(email)) {
            return "Email không được để trống";
        }
        if (!isValidEmail(email)) {
            return "Email không hợp lệ";
        }
        return null;
    }
    
    public static String getPhoneError(String phone) {
        if (!isNotEmpty(phone)) {
            return "Số điện thoại không được để trống";
        }
        if (!isValidPhone(phone)) {
            return "Số điện thoại không hợp lệ (10-11 chữ số)";
        }
        return null;
    }
    
    public static String getSKUError(String sku) {
        if (!isNotEmpty(sku)) {
            return "Mã SKU không được để trống";
        }
        if (!isValidSKU(sku)) {
            return "Mã SKU không hợp lệ (3-20 ký tự, chỉ chữ, số, gạch ngang)";
        }
        return null;
    }
    
    public static String getPriceError(BigDecimal price, String fieldName) {
        if (price == null) {
            return fieldName + " không được để trống";
        }
        if (!isPositive(price)) {
            return fieldName + " phải lớn hơn 0";
        }
        return null;
    }
    
    public static String getQuantityError(int quantity) {
        if (!isNonNegative(quantity)) {
            return "Số lượng phải >= 0";
        }
        return null;
    }
}