package net.jxta.impl.membership.pse;

import net.jxta.document.XMLSignature;
import net.jxta.document.XMLSignatureInfo;
import net.jxta.membership.pse.IPSEAdvertisementSignatureToken;

/**
 * PSEAdvertismentSignatureToken returned by signAdvertisement
 */
public class PSEAdvertisementSignatureToken implements IPSEAdvertisementSignatureToken {
    private XMLSignatureInfo xmlSignatureInfo;
    private XMLSignature xmlSignature;
    
    
    PSEAdvertisementSignatureToken(XMLSignatureInfo xmlSignatureInfo, XMLSignature xmlSignature) {
        this.xmlSignatureInfo = xmlSignatureInfo;
        this.xmlSignature = xmlSignature;
    }
    /**
     * If the advertisement is validated with the signature then true
     *
     * @return boolean isValid
     */
    @Override
	public XMLSignatureInfo getXMLSignatureInfo() {
        return xmlSignatureInfo;
    }
    /**
     * If the peerid that signed the advertisment is present in the
     * membership keystore then true
     *
     * @return boolean isMember
     */
    @Override
	public XMLSignature getXMLSignature() {
        return xmlSignature;
    }
}
