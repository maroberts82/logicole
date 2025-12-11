package logicole.servers.abi.business.barcodes;


import logicole.common.general.exception.ApplicationException;

public class BarcodeException extends ApplicationException {

    public BarcodeException(String message) {
        super(message);
    }
}
