package logicole.servers.communications.business.translation.datamodel;

public class OrderStatusInquiryEdi869LineItem {
    public Record225 record225;
    public Record235 record235;
    public Record245 record245;

    public OrderStatusInquiryEdi869LineItem() {
        record225 = new Record225();
        record235 = new Record235();
        record245 = new Record245();
    }
}
