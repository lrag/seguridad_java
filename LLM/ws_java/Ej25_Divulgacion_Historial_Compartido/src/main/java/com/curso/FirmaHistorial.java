package com.curso;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.List;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.curso.ControladorChat.Turno;

// Firma HMAC-SHA256 del historial de una conversacion. La clave solo la conoce
// el servidor: el cliente guarda el historial y la firma, pero no puede
// fabricar una firma valida para un historial que el servidor no haya
// devuelto. La firma incluye el idUsuario, para que no sirva el historial
// firmado de otro usuario.
@Component
public class FirmaHistorial {

    private final SecretKeySpec clave;

    public FirmaHistorial(@Value("${historial.clave-firma}") String clave) {
        this.clave = new SecretKeySpec(clave.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
    }

    public String firmar(String idUsuario, List<Turno> historial) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(clave);
            anadir(mac, idUsuario);
            for (Turno turno : historial) {
                anadir(mac, turno.rol());
                anadir(mac, turno.texto());
            }
            return Base64.getEncoder().encodeToString(mac.doFinal());
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }

    // Un historial vacio no necesita firma (es el inicio de la conversacion).
    // Si hay historial, la firma tiene que coincidir con la que calcula el
    // servidor; MessageDigest.isEqual compara en tiempo constante.
    public boolean esValida(String idUsuario, List<Turno> historial, String firma) {
        if (historial.isEmpty()) {
            return true;
        }
        if (firma == null) {
            return false;
        }
        String esperada = firmar(idUsuario, historial);
        return MessageDigest.isEqual(
                esperada.getBytes(StandardCharsets.UTF_8),
                firma.getBytes(StandardCharsets.UTF_8));
    }

    // Cada campo va precedido de su longitud: sin ella, ("ab", "c") y
    // ("a", "bc") producirian la misma firma.
    private static void anadir(Mac mac, String texto) {
        byte[] bytes = (texto == null ? "" : texto).getBytes(StandardCharsets.UTF_8);
        mac.update(ByteBuffer.allocate(4).putInt(bytes.length).array());
        mac.update(bytes);
    }
}
