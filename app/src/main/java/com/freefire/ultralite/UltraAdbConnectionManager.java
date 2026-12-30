package com.freefire.ultralite;

import android.content.Context;
import android.os.Build;
import android.sun.misc.BASE64Encoder;
import android.sun.security.provider.X509Factory;
import android.sun.security.x509.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.security.cert.Certificate;
import java.security.cert.CertificateFactory;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.Date;
import io.github.muntashirakon.adb.AbsAdbConnectionManager;

public final class UltraAdbConnectionManager extends AbsAdbConnectionManager {
    private static UltraAdbConnectionManager instance;
    private final PrivateKey privateKey;
    private final Certificate certificate;

    public static synchronized UltraAdbConnectionManager getInstance(Context context) throws Exception {
        if (instance == null) instance = new UltraAdbConnectionManager(context.getApplicationContext());
        return instance;
    }

    private UltraAdbConnectionManager(Context context) throws Exception {
        setApi(Build.VERSION.SDK_INT);
        File keyFile = new File(context.getFilesDir(), "adb_host_private.key");
        File certFile = new File(context.getFilesDir(), "adb_host_cert.pem");
        PrivateKey key = null;
        Certificate cert = null;
        if (keyFile.exists() && certFile.exists()) {
            byte[] bytes = new byte[(int) keyFile.length()];
            try (InputStream in = new FileInputStream(keyFile)) { int n = in.read(bytes); if (n != bytes.length) throw new IOException("Chave incompleta"); }
            key = KeyFactory.getInstance("RSA").generatePrivate(new PKCS8EncodedKeySpec(bytes));
            try (InputStream in = new FileInputStream(certFile)) { cert = CertificateFactory.getInstance("X.509").generateCertificate(in); }
        }
        if (key == null || cert == null) {
            KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
            generator.initialize(2048, new SecureRandom());
            KeyPair pair = generator.generateKeyPair();
            key = pair.getPrivate();
            String algorithm = "SHA512withRSA";
            Date from = new Date();
            Date to = new Date(System.currentTimeMillis() + 365L * 24 * 60 * 60 * 1000);
            X500Name name = new X500Name("CN=FreeFire Ultra Lite ADB");
            CertificateExtensions extensions = new CertificateExtensions();
            extensions.set("SubjectKeyIdentifier", new SubjectKeyIdentifierExtension(new KeyIdentifier(pair.getPublic()).getIdentifier()));
            X509CertInfo info = new X509CertInfo();
            info.set("version", new CertificateVersion(2));
            info.set("serialNumber", new CertificateSerialNumber(new SecureRandom().nextInt() & Integer.MAX_VALUE));
            info.set("algorithmID", new CertificateAlgorithmId(AlgorithmId.get(algorithm)));
            info.set("subject", new CertificateSubjectName(name));
            info.set("key", new CertificateX509Key(pair.getPublic()));
            info.set("validity", new CertificateValidity(from, to));
            info.set("issuer", new CertificateIssuerName(name));
            info.set("extensions", extensions);
            X509CertImpl generated = new X509CertImpl(info);
            generated.sign(key, algorithm);
            cert = generated;
            try (OutputStream out = new FileOutputStream(keyFile)) { out.write(key.getEncoded()); }
            BASE64Encoder encoder = new BASE64Encoder();
            try (OutputStream out = new FileOutputStream(certFile)) {
                out.write(X509Factory.BEGIN_CERT.getBytes(StandardCharsets.UTF_8));
                out.write('\n'); encoder.encode(cert.getEncoded(), out); out.write('\n');
                out.write(X509Factory.END_CERT.getBytes(StandardCharsets.UTF_8));
            }
        }
        privateKey = key;
        certificate = cert;
    }

    @Override protected PrivateKey getPrivateKey() { return privateKey; }
    @Override protected Certificate getCertificate() { return certificate; }
    @Override protected String getDeviceName() { return "FreeFireUltraLite"; }
}
