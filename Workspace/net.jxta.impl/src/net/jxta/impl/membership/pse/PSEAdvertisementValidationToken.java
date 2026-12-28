package net.jxta.impl.membership.pse;

import net.jxta.membership.pse.IPSEAdvertisementValidationToken;

/**
 * PSEAdvertismentValidationToken returned by validateAdvertisement
 */
public class PSEAdvertisementValidationToken implements IPSEAdvertisementValidationToken {
    private boolean isValid = false;
    private boolean isMember = false;
    private boolean isCorrectMembershipKey = false;
    
    PSEAdvertisementValidationToken(boolean isValid, boolean isMember, boolean isCorrectMembershipKey) {
        this.isValid = isValid;
        this.isMember = isMember;
        this.isCorrectMembershipKey = isCorrectMembershipKey;
    }
    
    /**
     * If the advertisement is validated with the signature then true
     *
     * @return boolean isValid
     */
    @Override
    public boolean isValid() {
        return isValid;
    }
    /**
     * If the peerid that signed the advertisment is present in the
     * membership keystore then true
     *
     * @return boolean isMember
     */
    @Override
   public boolean isMember() {
        return isMember;
    }
    /**
     * If the publickey (corresponding to the peerid) in the keystore is
     * identical to the public key supplied with the advertisement then
     * true
     *
     * @return boolean isValid
     */
    @Override
    public boolean isCorrectMembershipKey() {
        return isCorrectMembershipKey;
    }
}