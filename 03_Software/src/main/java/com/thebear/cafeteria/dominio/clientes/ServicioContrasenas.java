package com.thebear.cafeteria.dominio.clientes;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Hash de contraseñas con <b>PBKDF2-HMAC-SHA256</b>, sal aleatoria de 16 bytes y número de
 * iteraciones configurable. Formato guardado: {@code pbkdf2$iteraciones$sal$hash} (Base64).
 *
 * <p>La comparación usa tiempo constante ({@link MessageDigest#isEqual}).</p>
 */
public final class ServicioContrasenas {

    /** Longitud de la sal en bytes. */
    private static final int BYTES_SAL = 16;

    /** Longitud del hash en bits. */
    private static final int BITS_HASH = 256;

    /** Generador aleatorio criptográfico. */
    private static final SecureRandom ALEATORIO = new SecureRandom();

    /** Iteraciones para hashes nuevos. */
    private final int iteraciones;

    /**
     * Crea el servicio.
     *
     * @param iteraciones iteraciones de PBKDF2
     */
    public ServicioContrasenas(int iteraciones) {
        if (iteraciones < 1_000) {
            throw new IllegalArgumentException("Se requieren al menos 1000 iteraciones");
        }
        this.iteraciones = iteraciones;
    }

    /**
     * Valida que una contraseña cumpla la política: 8 a 64 caracteres, con al menos una letra
     * y un número.
     *
     * @param contrasena contraseña en claro
     * @throws IllegalArgumentException si no cumple
     */
    public static void validarPolitica(String contrasena) {
        if (contrasena == null || contrasena.length() < 8 || contrasena.length() > 64
                || !contrasena.matches(".*[A-Za-zÁÉÍÓÚáéíóúÑñ].*") || !contrasena.matches(".*\\d.*")) {
            throw new IllegalArgumentException("La contraseña debe tener de 8 a 64 caracteres, con al menos una letra y un número");
        }
    }

    /**
     * Calcula el hash de una contraseña con una sal nueva.
     *
     * @param contrasena contraseña en claro
     * @return hash en formato {@code pbkdf2$iteraciones$sal$hash}
     */
    public String calcularHash(String contrasena) {
        byte[] sal = new byte[BYTES_SAL];
        ALEATORIO.nextBytes(sal);
        byte[] hash = derivar(contrasena, sal, iteraciones);
        Base64.Encoder b64 = Base64.getEncoder();
        return "pbkdf2$" + iteraciones + "$" + b64.encodeToString(sal) + "$" + b64.encodeToString(hash);
    }

    /**
     * Verifica una contraseña contra un hash guardado.
     *
     * @param contrasena contraseña en claro
     * @param guardado   hash guardado
     * @return {@code true} si coincide
     */
    public boolean verificar(String contrasena, String guardado) {
        if (contrasena == null || guardado == null) {
            return false;
        }
        String[] partes = guardado.split("\\$");
        if (partes.length != 4 || !"pbkdf2".equals(partes[0])) {
            return false;
        }
        try {
            int iter = Integer.parseInt(partes[1]);
            byte[] sal = Base64.getDecoder().decode(partes[2]);
            byte[] esperado = Base64.getDecoder().decode(partes[3]);
            return MessageDigest.isEqual(esperado, derivar(contrasena, sal, iter));
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    /**
     * Deriva la clave con PBKDF2.
     *
     * @param contrasena contraseña
     * @param sal        sal
     * @param iter       iteraciones
     * @return bytes del hash
     */
    private static byte[] derivar(String contrasena, byte[] sal, int iter) {
        PBEKeySpec especificacion = new PBEKeySpec(contrasena.toCharArray(), sal, iter, BITS_HASH);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(especificacion).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("PBKDF2 no disponible", e);
        } finally {
            especificacion.clearPassword();
        }
    }
}
