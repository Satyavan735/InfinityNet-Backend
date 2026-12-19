package com.infinitynet.Infinitynetbackend.util;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

public class RazorpaySignatureValidator {
    private static final String HMAC_SHA256_ALGORITHM = "HmacSHA256";
    /**
     * Validates Razorpay webhook signatures
     * //@param data The raw string to hash (order_id + "|" + payment_id)
     * //@param secret Your Razorpay webhook secret
     * //@return Base64 encoded HMAC-SHA256 signature
     */
    public static String calculateRFC2104HMAC(String data,String secret)throws NoSuchAlgorithmException, InvalidKeyException {
        Mac hmacSha256=Mac.getInstance(HMAC_SHA256_ALGORITHM);
        SecretKeySpec secret_key=new SecretKeySpec(secret.getBytes(),HMAC_SHA256_ALGORITHM);
        hmacSha256.init(secret_key);
        byte[] hash=hmacSha256.doFinal(data.getBytes());
        return Base64.getEncoder().encodeToString(hash);
    }
}
