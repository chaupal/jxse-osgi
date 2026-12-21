import java.security.Security;
import java.security.cert.X509Certificate;

/** Exercise the same PSE implementation through either class loader. */
public class CertificateSmoke {
    public static void main(String[] args) throws Exception {
        Class.forName("net.jxta.id.IDFactory").getMethod("newPeerGroupID").invoke(null);
        check(Class.forName("net.jxta.impl.membership.pse.PSEUtils"));
    }

    static void check(Class<?> pse) throws Exception {
        Class<?> issuer = pse.getClassLoader().loadClass(pse.getName() + "$IssuerInfo");
        Object info = pse.getMethod("genCert", String.class, issuer).invoke(null, "Chaupal", null);
        X509Certificate cert = (X509Certificate) issuer.getField("cert").get(info);
        cert.verify(cert.getPublicKey(), "BC");
        System.out.println("Java " + System.getProperty("java.version") + " verified PSE certificate with "
                + Security.getProvider("BC").getInfo());
    }
}
