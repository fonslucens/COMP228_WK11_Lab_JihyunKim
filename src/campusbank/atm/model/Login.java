package campusbank.atm.model;

// Holds what the user typed on the login screen.
// The setters check the values, so a Login object is always valid.
public class Login {
    private String acctNo;
    private String pin;

    public Login(String acctNo, String pin) {
        setAcctNo(acctNo);
        setPin(pin);
    }

    public String getAcctNo() {
        return acctNo;
    }

    public void setAcctNo(String acctNo) {
        if (acctNo == null || acctNo.trim().isEmpty()) {
            throw new IllegalArgumentException("Please enter your account number.");
        }
        acctNo = acctNo.trim();
        if (acctNo.length() > 20 || !isDigits(acctNo)) {
            throw new IllegalArgumentException("Account number must be digits only (max 20).");
        }
        this.acctNo = acctNo;
    }

    public String getPin() {
        return pin;
    }

    public void setPin(String pin) {
        if (pin == null || pin.trim().isEmpty()) {
            throw new IllegalArgumentException("Please enter your PIN.");
        }
        pin = pin.trim();
        if (pin.length() != 4 || !isDigits(pin)) {
            throw new IllegalArgumentException("PIN must be exactly 4 digits.");
        }
        this.pin = pin;
    }

    // true if every character is 0-9
    private boolean isDigits(String text) {
        for (int i = 0; i < text.length(); i++) {
            if (!Character.isDigit(text.charAt(i))) {
                return false;
            }
        }
        return true;
    }
}
