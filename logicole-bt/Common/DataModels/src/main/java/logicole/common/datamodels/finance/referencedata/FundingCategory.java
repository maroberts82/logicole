package logicole.common.datamodels.finance.referencedata;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.finance.response.Balances;

public class FundingCategory {
    public CommodityCodeRef commodityCodeRef;
    public MonetaryValue target = new MonetaryValue();
    public Balances balances = new Balances();
    public boolean isUtilized = false;

    public FundingCategory() {this.commodityCodeRef = new CommodityCodeRef();}
    public FundingCategory(CommodityCode src) {
        this.commodityCodeRef = src.getRef();
    }

    public FundingCategory(CommodityCodeRef commodityCodeRef, Balances balances) {
        this.commodityCodeRef = commodityCodeRef;
        this.balances = balances;
        this.isUtilized = balances.hasBalances();
    }
}