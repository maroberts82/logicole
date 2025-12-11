package logicole.servers.communications.business.translation.utility;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.general.util.string.StringUtil;
import logicole.servers.communications.business.translation.datamodel.*;
import org.apache.commons.lang3.StringUtils;

import javax.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class RecordParser {

    public Record100 parseRecord100(String rec100) {
        Record100 record100 = new Record100();

        if (rec100.length() < 386) {
            rec100 = StringUtil.safeRightPad(rec100, 386, " ");
        }

        record100.tradingPartnerCode = rec100.substring(3, 3 + 15).trim();
        record100.sourceOfSupplyMethod = rec100.substring(18, 18 + 28);
        record100.sourceOfSupplyForm = rec100.substring(46, 46 + 40).trim();
        record100.serialNumber = rec100.substring(86, 86 + 10).trim();
        record100.dueinStatUserId = rec100.substring(96, 96 + 8);
        record100.destinationAddress = rec100.substring(104, 104 + 128).trim();
        record100.directAccountNum = rec100.substring(232, 232 + 25).trim();
        record100.login1 = rec100.substring(257, 257 + 18).trim();
        record100.login2 = rec100.substring(275, 275 + 18).trim();
        record100.password1 = rec100.substring(293, 293 + 18).trim();
        record100.password2 = rec100.substring(311, 311 + 18).trim();
        record100.defaultSubject = rec100.substring(329, 329 + 40).trim();
        record100.sourceOfSupplyCode = rec100.substring(369, 369 + 3).trim();
        record100.serviceOrgId = rec100.substring(372, 372 + 6).trim();
        record100.customerOrgId = rec100.substring(378, 378 + 6).trim();
        record100.militaryServiceId = rec100.substring(384, 384 + 2).trim();
        if (rec100.length() > 386) {
            record100.ddnIndicator = rec100.substring(386, 386 + 1).trim();
        }

        return record100;
    }

    public Record110 parseRecord110For812(String rec110) {
        Record110 record110 = new Record110();

        if (rec110.length() < 57) {
            rec110 = StringUtil.safeRightPad(rec110, 57, " ");
        }

        record110.transactionDate = rec110.substring(11, 11 + 8).trim();
        record110.supplementalAddress = rec110.substring(19, 19 + 6).trim();
        record110.organizationId = rec110.substring(25, 25 + 6).trim();
        record110.phoneNumber = rec110.substring(31, 31 + 16).trim();
        record110.blockNumber = rec110.substring(47, 47 + 3).trim();
        record110.recordCount = rec110.substring(50, 50 + 6).trim();

        return record110;
    }

    public Record110 parseRecord110ForBSM821(String rec110) {
        Record110 record110 = new Record110();

        if (rec110.length() < 32) {
            rec110 = StringUtil.safeRightPad(rec110, 32, " ");
        }

        record110.transactionDate = rec110.substring(23, 23 + 8);

        return record110;
    }

    public Record110 parseRecord110ForEdi821(String rec110) {
        Record110 record110 = new Record110();

        if (rec110.length() < 46) {
            rec110 = StringUtil.safeRightPad(rec110, 46, " ");
        }

        record110.supplementalAddress = rec110.substring(3, 3 + 6).trim();
        record110.batchTotal = rec110.substring(9, 9 + 11).trim();
        record110.blockNumber = rec110.substring(20, 20 + 3).trim();
        record110.recordCount = rec110.substring(23, 23 + 6).trim();
        record110.transactionDate = rec110.substring(29, 29 + 8);
        record110.currentFiscalYear = rec110.substring(37, 37 + 8).trim();

        return record110;
    }

    public Record110 parseRecord110ForEdi821P(String rec110) {
        Record110 record110 = new Record110();

        if (rec110.length() < 10) {
            rec110 = StringUtil.safeRightPad(rec110, 10, " ");
        }

        record110.supplementalAddress = rec110.substring(3, 3 + 6);

        return record110;
    }

    public Record110 parseRecord110ForEdi814or846F(String rec110) {
        Record110 record110 = new Record110();

        if (rec110.length() < 21) {
            rec110 = StringUtil.safeRightPad(rec110, 21, " ");
        }

        record110.organizationId = rec110.substring(3, 3 + 6).trim();
        record110.blockNumber = rec110.substring(9, 9 + 3).trim();
        record110.transactionDate = rec110.substring(12, 12 + 8).trim();

        return record110;
    }

    public Record110 parseRecord110For940(String rec110) {
        Record110 record110 = new Record110();

        if (rec110.length() < 107) {
            rec110 = StringUtil.safeRightPad(rec110, 107, " ");
        }

        record110.contractNumber = rec110.substring(3, 3 + 16).trim();
        record110.callNumber = rec110.substring(19, 19 + 8).trim();
        record110.transactionDate = rec110.substring(27, 27 + 10).trim();
        record110.totalNumberOfDueIns = rec110.substring(37, 37 + 10).trim();
        record110.deliveryMethodTypeCode = rec110.substring(47, 47 + 3).trim();
        record110.mtfDunsNumber = rec110.substring(50, 50 + 9).trim();
        record110.projectCode = rec110.substring(59, 59 + 3).trim();
        record110.primeVendorCode = rec110.substring(62, 62 + 3).trim();
        record110.primeVendorCreditIndicator = rec110.substring(65, 65 + 1).trim();
        record110.dfasDocumentNumber = rec110.substring(66, 66 + 14).trim();
        record110.transactionTypeCode = rec110.substring(80, 80 + 2).trim();
        record110.actionCode = rec110.substring(82, 82 + 2).trim();
        record110.suffixCode = rec110.substring(84, 84 + 1).trim();
        record110.supplyDic = rec110.substring(85, 85 + 3).trim();
        record110.fromRIC = rec110.substring(88, 88 + 3).trim();
        record110.ain = rec110.substring(91, 91 + 15).trim();

        return record110;
    }

    public Record110 parseRecord110ForMedsurge830(String rec110) {
        Record110 record110 = new Record110();

        if (rec110.length() < 40) {
            rec110 = StringUtil.safeRightPad(rec110, 40, " ");
        }

        record110.forecastType = rec110.substring(3,3 + 2).trim();
        record110.startDate = rec110.substring(5, 5 + 8).trim();
        record110.historyEndDate = rec110.substring(13, 13 + 8).trim();
        record110.contractNumber = rec110.substring(21, 21 + 16).trim();
        record110.scheduleType = rec110.substring(37, 37 + 2).trim();

        return record110;
    }

    public Record110 parseRecord110ForEdi850And860(String rec110) {
        Record110 record110 = new Record110();

        if (rec110.length() < 112) {
            rec110 = StringUtil.safeRightPad(rec110, 112, " ");
        }

        record110.contractNumber = rec110.substring(3, 3 + 25).trim();
        record110.callNumber = rec110.substring(28, 28 + 19).trim();
        record110.transactionDate = rec110.substring(47, 47 + 10).trim();
        record110.totalNumberOfDueIns = rec110.substring(57, 57 + 10).trim();
        record110.deliveryMethodTypeCode = rec110.substring(67, 67 + 3).trim();
        record110.mtfDunsNumber = rec110.substring(70, 70 + 9).trim();
        record110.projectCode = rec110.substring(79, 79 + 3).trim();
        record110.primeVendorCode = rec110.substring(82, 82 + 3).trim();
        record110.primeVendorCreditIndicator = rec110.substring(85, 85 + 1).trim();
        record110.dfasDocumentNumber = rec110.substring(86, 86 + 14).trim();
        record110.deaNumber = rec110.substring(100, 100 + 9).trim();
        record110.holdingIndicator = rec110.substring(109, 109 + 2).trim();

        return record110;
    }

    public Record110 parseRecord110ForEdi861(String rec110) {
        Record110 record110 = new Record110();

        if (rec110.length() < 26) {
            rec110 = StringUtil.safeRightPad(rec110, 26, " ");
        }

        record110.fundCode = rec110.substring(3, 3 + 2).trim();
        record110.routingIdentifierCode = rec110.substring(5, 5 + 3).trim();
        record110.supplementalAddress = rec110.substring(8, 8 + 6).trim();
        record110.blockNumber = rec110.substring(14, 14 + 3).trim();
        record110.transactionDate = rec110.substring(17, 17 + 8).trim();

        return record110;
    }


    public Record112 parseRecord112(String rec112) {
        Record112 record112 = new Record112();

        if (rec112.length() < 114) {
            rec112 = StringUtil.safeRightPad(rec112, 114, " ");
        }

        record112.partnerId = rec112.substring(3, 3 + 20).trim();
        record112.partnerTypeId = rec112.substring(23, 23 + 10).trim();
        record112.partnerAppId = rec112.substring(33, 33 + 20).trim();
        record112.dmlssId = rec112.substring(53, 53 + 20).trim();
        record112.dmlssTypeId = rec112.substring(73, 73 + 10).trim();
        record112.dmlssAppId = rec112.substring(83, 83 + 20).trim();
        record112.controlNumber = removeLeadingZerosFromControlNumber(rec112.substring(103, 103 + 9).trim());
        record112.testIndicator = rec112.substring(112, 112 + 1).trim();

        return record112;
    }

    public Record125 parseRecord125(String rec125) {
        Record125 record125 = new Record125();

        if (rec125.length() < 178) {
            rec125 = StringUtil.safeRightPad(rec125, 178, " ");
        }

        record125.organizationId = rec125.substring(3, 3 + 6).trim();
        record125.documentIdentifierCode = rec125.substring(9, 9 + 3).trim();
        record125.routingIdentifierCode = rec125.substring(12, 12 + 3).trim();
        record125.transactionPurposeCode = rec125.substring(15, 15 + 2).trim();
        record125.locationReconciliationType = rec125.substring(17, 17 + 1).trim();
        record125.contractNumber = rec125.substring(18, 18 + 25).trim();
        record125.callNumber = rec125.substring(43, 43 + 19).trim();
        record125.blockNumber = rec125.substring(62, 62 + 3).trim();
        record125.aoName = rec125.substring(65, 65 + 32).trim();
        record125.aoPhone = rec125.substring(97, 97 + 16).trim();
        record125.purchaseCardVendor = rec125.substring(113, 113 + 32).trim();
        record125.purchaseCardNumber = rec125.substring(145, 145 + 16).trim();
        record125.billingOfficeAccountingNumber = rec125.substring(161, 161 + 16).trim();

        return record125;
    }

    public Record125 parseRecord125ForWawf861(String rec125) {
        Record125 record125 = new Record125();

        if (rec125.length() < 253) {
            rec125 = StringUtil.safeRightPad(rec125, 253, " ");
        }

        record125.transactionPurposeCode = rec125.substring(3, 3 + 2).trim();
        record125.actionCode = rec125.substring(5, 5 + 2).trim();
        record125.finalShipIndicator = rec125.substring(7, 7 + 2).trim();
        record125.shipmentNumber = rec125.substring(9, 9 + 22).trim();
        record125.acceptorUserId = rec125.substring(31, 31 + 30).trim();
        record125.aoPhone = rec125.substring(61, 61 + 16).trim();
        record125.acceptorEmailAddress = rec125.substring(77, 77 + 80).trim();
        record125.aoName = rec125.substring(157, 157 + 20).trim();
        record125.receivedDate = rec125.substring(177, 177 + 8).trim();
        record125.acceptedDate = rec125.substring(185, 185 + 8).trim();
        record125.rejectedDate = rec125.substring(193, 193 + 8).trim();
        record125.rejectOrHoldIndicator = rec125.substring(201, 201 + 1).trim();
        record125.contractNumber = rec125.substring(202, 202 + 25).trim();
        record125.callNumber = rec125.substring(227, 227 + 19).trim();
        record125.shipToDodaac = rec125.substring(246, 246 + 6).trim();

        return record125;
    }

    public Record130 parseRecord130(String rec130) {
        Record130 record130 = new Record130();

        if (rec130.length() < 15) {
            rec130 = StringUtil.safeRightPad(rec130, 15, " ");
        }

        record130.organizationId = rec130.substring(3, 3 + 6).trim();
        record130.routingIdentifierCode = rec130.substring(9, 9 + 3).trim();
        record130.transactionPurposeCode = rec130.substring(12, 12 + 2).trim();

        return record130;
    }



    public Record150 parseRecord150(String rec150) {
        Record150 record150 = new Record150();

        if (rec150.length() < 209) {
            rec150 = StringUtil.safeRightPad(rec150, 209, " ");
        }

        record150.shipToAddressLine1 = rec150.substring(3, 3 + 25).trim();
        record150.shipToAddressLine2 = rec150.substring(28, 28 + 25).trim();
        record150.shipToCity = rec150.substring(53, 53 + 25).trim();
        record150.shipToState = rec150.substring(78, 78 + 50).trim();
        record150.shipToZipCode = rec150.substring(128, 128 + 15).trim();
        record150.shipToCountry = rec150.substring(143, 143 + 25).trim();
        record150.shipToName = rec150.substring(168, 168 + 40).trim();

        return record150;

    }

    public Record165 parseRecord165(String rec165) {
        Record165 record165 = new Record165();

        if (rec165.length() < 125) {
            rec165 = StringUtil.safeRightPad(rec165, 125, " ");
        }

        record165.purchaseCardName = rec165.substring(3, 3 + 50).trim();
        record165.purchaseCardNumber = rec165.substring(53, 53 + 16).trim();
        record165.expirationDate = rec165.substring(69, 69 + 10).trim();
        record165.holderName = rec165.substring(79, 79 + 45).trim();

        return record165;
    }

    public Record170 parseRecord170(String rec170) {
        Record170 record170 = new Record170();

        if (rec170.length() < 217) {
            rec170 = StringUtil.safeRightPad(rec170, 217, " ");
        }

        record170.requiredDeliveryDate = rec170.substring(3, 3 + 10).trim();
        record170.operationsAndMaintenanceAppropriation = rec170.substring(13, 13 + 106).trim();
        record170.freightOnBoard = rec170.substring(119, 119 + 11).trim();
        record170.smallBusinessIndicator = rec170.substring(130, 130 + 1).trim();
        record170.disadvantagedIndicator = rec170.substring(131, 131 + 1).trim();
        record170.womanOwnedIndicator = rec170.substring(132, 132 + 1).trim();
        record170.discountTerms = rec170.substring(133, 133 + 30).trim();
        record170.contractOfficerFirstName = rec170.substring(163, 163 + 15).trim();
        record170.contractOfficerLastName = rec170.substring(178, 178 + 15).trim();
        record170.total = rec170.substring(193, 193 + 11).trim();
        record170.standingOrderIndicator = rec170.substring(204, 204 + 1).trim();
        record170.typeCode = rec170.substring(205, 205 + 3).trim();
        record170.operationsAndMaintenanceOrStockFundedCode = rec170.substring(208, 208 + 1).trim();
        record170.fundingCategoryCode = rec170.substring(209, 209 + 1).trim();
        record170.contractingDodaac = rec170.substring(210, 210 + 6).trim();

        return record170;
    }

    public Record175 parseRecord175(String rec175) {
        Record175 record175 = new Record175();

        if (rec175.length() < 13) {
            rec175 = StringUtil.safeRightPad(rec175, 13, " ");
        }

        record175.signalCode = rec175.substring(3, 3 + 1).trim();
        record175.fundCode = rec175.substring(4, 4 + 2).trim();
        record175.supplementaryAddress = rec175.substring(6, 6 + 6).trim();

        return record175;
    }


    public Record200 parseRecord200for812(String rec200) {
        Record200 record200 = new Record200();

        if (rec200.length() < 23) {
            rec200 = StringUtil.safeRightPad(rec200, 23, " ");
        }

        record200.totalPrice = convertToEdiQuantity(rec200.substring(3, 3 + 10).trim());  // This is treated as a quantity type number and should not be processed with convertToEdiCurrency.
        record200.debitCreditIndicator = rec200.substring(13, 13 + 1).trim();
        record200.fiscalYearObligation = rec200.substring(14, 14 + 8).trim();

        return record200;
    }

    public Record200 parseRecord200ForBSM821(String rec200) {
        Record200 record200 = new Record200();

        if (rec200.length() < 86) {
            rec200 = StringUtil.safeRightPad(rec200, 86, " ");
        }

        record200.totalPrice = convertToEdiCurrency(rec200.substring(3, 3 + 10).trim());
        record200.documentNumber = rec200.substring(13, 13 + 15).trim();
        record200.contractNumber = rec200.substring(28, 28 + 25).trim();
        record200.callNumber = rec200.substring(53, 53 + 19).trim();
        record200.transactionCode = rec200.substring(72, 72 + 3).trim();
        record200.financialCode = rec200.substring(75, 75 + 10).trim();

        return record200;
    }

    public Record200 parseRecord200ForEdi821(String rec200) {
        Record200 record200 = new Record200();

        if (rec200.length() < 299) {
            rec200 = StringUtil.safeRightPad(rec200, 299, " ");
        }

        record200.dueInQuantity = convertToEdiQuantity(rec200.substring(3, 3 + 6).trim());
        record200.vendorItemNumber = rec200.substring(9, 9 + 32).trim();
        record200.unitOfPurchaseCode = rec200.substring(41, 41 + 2).trim();
        record200.customerReversalIndicator = rec200.substring(43, 43 + 1);
        record200.totalPrice = convertToEdiCurrency(rec200.substring(44, 44 + 10).trim());
        record200.documentType = rec200.substring(54, 54 + 1).trim();
        record200.transactionDate = rec200.substring(55, 55 + 8).trim();
        record200.fiscalYearObligation = rec200.substring(63, 63 + 8).trim();
        record200.documentNumber = rec200.substring(71, 71 + 15).trim();
        record200.organizationId = rec200.substring(86, 86 + 6).trim();
        record200.materialCatalogCode = rec200.substring(92, 92 + 5).trim();
        record200.piinAcrn = rec200.substring(97, 97 + 2).trim();
        record200.contractNumber = rec200.substring(99, 99 + 25).trim();
        record200.callNumber = rec200.substring(124, 124 + 8).trim();
        record200.sourceOfSupplyTypeCode = rec200.substring(132, 132 + 3).trim();
        record200.transactionCode = rec200.substring(135, 135 + 3).trim();
        record200.elementOfResourceCode = rec200.substring(138, 138 + 8).trim();
        record200.expenseCenter = rec200.substring(146, 146 + 11).trim();
        record200.accountingRequirementsCode = rec200.substring(157, 157 + 1).trim();
        record200.debitCreditIndicator = rec200.substring(158, 158 + 1).trim();
        record200.financialCode = rec200.substring(159, 159 + 10).trim();
        record200.wrmCode = rec200.substring(169, 169 + 1).trim();
        record200.sourceOfSupplyCode = rec200.substring(170, 170 + 3).trim();
        record200.refundCode = rec200.substring(173, 173 + 1).trim();
        record200.suffixCode = rec200.substring(174, 174 + 1).trim();
        record200.stratTypeCode = rec200.substring(175, 175 + 3).trim();
        record200.projectCenter = rec200.substring(178, 178 + 11).trim();
        record200.oldUnitPrice = convertToEdiCurrency(rec200.substring(189, 189 + 10).trim());
        record200.adviceCode = rec200.substring(199, 199 + 2).trim();
        record200.commodityClassName = rec200.substring(201, 201 + 1).trim();
        record200.premiumTransportationCode = rec200.substring(202, 202 + 1).trim();
        record200.longItemDescription = rec200.substring(203, 203 + 78).trim();
        record200.purchaseOrderNumber = rec200.substring(281, 281 + 5).trim();
        record200.fastdataSosRic = rec200.substring(286, 286 + 10).trim();
        record200.amFundField = rec200.substring(296, 296 + 1).trim();
        record200.longCallNumber = rec200.substring(297, 297 + 19).trim();

        return record200;
    }


    public Record200 parseRecord200ForEdi821P(String rec200) {
        Record200 record200 = new Record200();

        if (rec200.length() < 52) {
            rec200 = StringUtil.safeRightPad(rec200, 52, " ");
        }

        record200.documentNumber = rec200.substring(3, 3 + 15).trim();
        record200.effectiveDate = rec200.substring(18, 18 + 8).trim();
        record200.amountCalculated = convertToEdiCurrency(rec200.substring(26, 26 + 11).trim());
        record200.serviceDesignator = rec200.substring(37, 37 + 3).trim();
        record200.dateTimePeriodCode = rec200.substring(40, 40 + 1).trim();
        record200.supplyBudgetCode = rec200.substring(41, 41 + 1).trim();
        record200.suffixCode = rec200.substring(42, 42 + 1).trim();
        record200.generalLedger = rec200.substring(43, 43 + 8).trim();

        return record200;
    }

    public Record200 parseRecord200ForEdi814(String rec200) {
        Record200 record200 = new Record200();

        if (rec200.length() < 165) {
            rec200 = StringUtil.safeRightPad(rec200, 165, " ");
        }

        record200.projectCenter = rec200.substring(3, 3 + 11).trim();

        record200.supplyTarget = rec200.substring(14, 14 + 10).trim();
        record200.supplySales = rec200.substring(24, 24 + 10).trim();
        record200.supplySurcharge = rec200.substring(34, 34 + 10).trim();
        record200.supplyReturns = rec200.substring(44, 44 + 10).trim();
        record200.supplyObligations = rec200.substring(54, 54 + 10).trim();

        record200.equipmentTarget = rec200.substring(64, 64 + 10).trim();
        record200.equipmentSales = rec200.substring(74, 74 + 10).trim();
        record200.equipmentSurcharge = rec200.substring(84, 84 + 10).trim();
        record200.equipmentReturns = rec200.substring(94, 94 + 10).trim();
        record200.equipmentObligations = rec200.substring(104, 104 + 10).trim();

        record200.pharmacyTarget = rec200.substring(114, 114 + 10).trim();
        record200.pharmacySales = rec200.substring(124, 124 + 10).trim();
        record200.pharmacySurcharge = rec200.substring(134, 134 + 10).trim();
        record200.pharmacyReturns = rec200.substring(144, 144 + 10).trim();
        record200.pharmacyObligations = rec200.substring(154, 154 + 10).trim();

        return record200;
    }

    public Record200 parseRecord200ForEdi846F(String rec200) {
        Record200 record200 = new Record200();

        if (rec200.length() < 159) {
            rec200 = StringUtil.safeRightPad(rec200, 159, " ");
        }

        record200.transactionCode = rec200.substring(3, 3 + 3).trim();
        record200.dueInQuantity = convertToEdiQuantity(rec200.substring(6, 6 + 6).trim());
        record200.sourceOfSupplyTypeCode = rec200.substring(12, 12 + 3).trim();
        record200.materialCatalogCode = rec200.substring(15, 15 + 5).trim();
        record200.typeItemId = rec200.substring(20, 20 + 32).trim();
        record200.unitOfPurchaseCode = rec200.substring(52, 52 + 2).trim();
        record200.suffixCode = rec200.substring(54, 54 + 1).trim();
        record200.adviceCode = rec200.substring(55, 55 + 2).trim();
        record200.totalPrice = convertToEdiCurrency(rec200.substring(57, 57 + 10).trim());
        record200.elementOfResourceCode = rec200.substring(67, 67 + 4).trim();
        record200.documentNumber = rec200.substring(71, 71 + 15).trim();
        record200.accountingRequirementsCode = rec200.substring(86, 86 + 1).trim();
        record200.transactionDate = rec200.substring(87, 87 + 8).trim();
        record200.expenseCenter = rec200.substring(95, 95 + 11).trim();
        record200.customerReversalIndicator = rec200.substring(106, 106 + 1).trim();
        record200.stratTypeCode = rec200.substring(107, 107 + 3).trim();
        record200.wrmCode = rec200.substring(110, 110 + 1).trim();
        record200.oldAccountingRequirementsCode = rec200.substring(111, 111 + 1).trim();
        record200.oldUnitPrice = convertToEdiCurrency(rec200.substring(112, 112 + 10).trim());
        record200.oldQuantity = convertToEdiQuantity(rec200.substring(122, 122 + 6).trim());
        record200.oldElementOfResource = rec200.substring(128, 128 + 4).trim();
        record200.equipmentId = rec200.substring(132, 132 + 1).trim();
        record200.refundCode = rec200.substring(133, 133 + 1).trim();
        record200.debitCreditIndicator = rec200.substring(134, 134 + 1).trim();
        record200.financialCode = rec200.substring(135, 135 + 10).trim();
        record200.materialManagementServiceFundCode = rec200.substring(145, 145 + 2).trim();
        record200.oldUnitOfSaleCode = rec200.substring(147, 147 + 2).trim();
        record200.signalCode = rec200.substring(149, 149 + 1).trim();
        record200.supplementaryAddress = rec200.substring(150, 150 + 6).trim();
        record200.customerFundCode = rec200.substring(156, 156 + 2);

        return record200;
    }

    public Record200 parseRecord200For940(String rec200) {
        Record200 record200 = new Record200();

        if (rec200.length() < 414) {
            rec200 = StringUtil.safeRightPad(rec200, 414, " ");
        }

        record200.controlLineItemNumber = rec200.substring(3, 3 + 10).trim();
        record200.documentNumber = rec200.substring(13, 13 + 14).trim();
        record200.dueInQuantity = convertToEdiQuantity(rec200.substring(27, 27 + 10).trim());
        record200.unitOfPurchaseCode = rec200.substring(37, 37 + 2).trim();
        record200.unitOfPurchasePrice = convertToEdiCurrency(rec200.substring(39, 39 + 11).trim());

        record200.dapaNumber = rec200.substring(50, 50 + 16).trim();
        record200.vendorItemNumber = rec200.substring(66, 66 + 32).trim();
        record200.typeItemId = rec200.substring(98, 98 + 6).trim();
        record200.shortItemDescription = rec200.substring(104, 104 + 40).trim();
        record200.amountCalculated = convertToEdiQuantity(rec200.substring(144, 144 + 11).trim());

        record200.manufacturerCatalogNumber = rec200.substring(155, 155 + 32).trim();
        record200.fundCenter = rec200.substring(187, 187 + 6).trim();
        record200.unitOfPurchaseQuantity = rec200.substring(193, 193 + 10).trim();

        record200.cognizanceCode = rec200.substring(203, 203 + 3).trim();
        record200.projectCode = rec200.substring(206, 206 + 3).trim();
        record200.adviceCode = rec200.substring(209, 209 + 2).trim();
        record200.demandCode = rec200.substring(211, 211 + 1).trim();
        record200.distributionCode = rec200.substring(212, 212 + 3).trim();
        record200.priorityCode = rec200.substring(215, 215 + 2).trim();
        record200.requiredDeliveryDate = rec200.substring(217, 217 + 10).trim();
        record200.elementOfResourceCode = rec200.substring(227, 227 + 8).trim();
        record200.signalCode = rec200.substring(235, 235 + 1).trim();
        record200.fundCode = rec200.substring(236, 236 + 2).trim();
        record200.supplementaryAddress = rec200.substring(238, 238 + 6).trim();
        record200.accountingRequirementsCode = rec200.substring(244, 244 + 1).trim();
        record200.federalSupplyClass = rec200.substring(245, 245 + 4).trim();
        record200.primarySource = rec200.substring(249, 249 + 40).trim();
        record200.modelNumber = rec200.substring(289, 289 + 16).trim();
        record200.expenseCenter = rec200.substring(305, 305 + 11).trim();
        record200.contractTypeCode = rec200.substring(316, 316 + 3).trim();
        record200.suffixCode = rec200.substring(319, 319 + 1).trim();
        record200.catalogControlledItemCode = rec200.substring(320, 320 + 1).trim();
        record200.mediaStatusCode = rec200.substring(321, 321 + 1).trim();
        record200.demilCode = rec200.substring(322, 322 + 1).trim();
        record200.conditionCode = rec200.substring(323, 323 + 1).trim();
        record200.dispAuthCode = rec200.substring(324, 324 + 1).trim();
        record200.preciousMetalsCode = rec200.substring(325, 325 + 1).trim();
        record200.nmfcCode = rec200.substring(326, 326 + 6).trim();
        record200.serialNumber = rec200.substring(332, 332 + 30).trim();
        record200.uii = rec200.substring(362, 362 + 50).trim();
        record200.adpe = rec200.substring(412, 412 + 1).trim();

        return record200;
    }

    public Record200 parseRecord200ForMedsurge830(String rec200) {
        Record200 record200 = new Record200();

        if (rec200.length() < 129) {
            rec200 = StringUtil.safeRightPad(rec200, 129, " ");
        }

        record200.typeId = rec200.substring(3, 3 + 1).trim();
        record200.vendorItemNumber = rec200.substring(4, 4 + 32).trim();
        record200.typeItemId = rec200.substring(36, 36 + 6).trim();
        record200.longItemDescription = rec200.substring(42, 42 + 48).trim();
        record200.customerId = rec200.substring(90, 90 + 6).trim();
        record200.dapaNumber = rec200.substring(96, 96 + 30).trim();
        record200.unitOfPurchaseCode = rec200.substring(126, 126 + 2).trim();

        return record200;
    }

    public Record200 parseRecord200For860(String rec200) {
        Record200 record200 = new Record200();

        if (rec200.length() < 320) {
            rec200 = StringUtil.safeRightPad(rec200, 320, " ");
        }

        record200.controlLineItemNumber = rec200.substring(3, 3 + 10).trim();
        record200.documentNumber = rec200.substring(13, 13 + 14).trim();
        record200.dueInQuantity = convertToEdiQuantity(rec200.substring(27, 27 + 10).trim());
        record200.unitOfPurchaseCode = rec200.substring(37, 37 + 2).trim();
        record200.unitOfPurchasePrice = rec200.substring(39, 39 + 11).trim();

        record200.dapaNumber = rec200.substring(50, 50 + 16).trim();
        record200.vendorItemNumber = rec200.substring(66, 66 + 32).trim();
        record200.typeItemId = rec200.substring(98, 98 + 6).trim();
        record200.shortItemDescription = rec200.substring(104, 104 + 40).trim();
        record200.amountCalculated = rec200.substring(144, 144 + 11).trim();

        record200.manufacturerCatalogNumber = rec200.substring(155, 155 + 32).trim();
        record200.fundCenter = rec200.substring(187, 187 + 6).trim();
        record200.unitOfPurchaseQuantity = convertToEdiQuantity(rec200.substring(193, 193 + 10).trim());

        record200.cognizanceCode = rec200.substring(203, 203 + 3).trim();
        record200.projectCode = rec200.substring(206, 206 + 3).trim();
        record200.adviceCode = rec200.substring(209, 209 + 2).trim();
        record200.demandCode = rec200.substring(211, 211 + 1).trim();
        record200.distributionCode = rec200.substring(212, 212 + 3).trim();
        record200.priorityCode = rec200.substring(215, 215 + 2).trim();
        record200.requiredDeliveryDate = rec200.substring(217, 217 + 10).trim();
        record200.elementOfResourceCode = rec200.substring(227, 227 + 8).trim();
        record200.signalCode = rec200.substring(235, 235 + 1).trim();
        record200.fundCode = rec200.substring(236, 236 + 2).trim();
        record200.supplementaryAddress = rec200.substring(238, 238 + 6).trim();
        record200.accountingRequirementsCode = rec200.substring(244, 244 + 1).trim();
        record200.federalSupplyClass = rec200.substring(245, 245 + 4).trim();
        record200.primarySource = rec200.substring(249, 249 + 40).trim();
        record200.modelNumber = rec200.substring(289, 289 + 16).trim();
        record200.expenseCenter = rec200.substring(305, 305 + 11).trim();
        record200.contractTypeCode = rec200.substring(316, 316 + 3).trim();

        return record200;
    }

    public Record200 parseRecord200ForEdi850(String rec200) {
        Record200 record200 = new Record200();

        if (rec200.length() < 334) {
            rec200 = StringUtil.safeRightPad(rec200, 334, " ");
        }

        record200.controlLineItemNumber = rec200.substring(3, 3 + 10).trim();
        record200.documentNumber = rec200.substring(13, 13 + 14).trim();
        record200.dueInQuantity = convertToEdiQuantity(rec200.substring(27, 27 + 10).trim());
        record200.unitOfPurchaseCode = rec200.substring(37, 37 + 2).trim();
        record200.unitOfPurchasePrice = rec200.substring(39, 39 + 11).trim();

        record200.dapaNumber = rec200.substring(50, 50 + 30).trim();
        record200.vendorItemNumber = rec200.substring(80, 80 + 32).trim();
        record200.typeItemId = rec200.substring(112, 112 + 6).trim();
        record200.shortItemDescription = rec200.substring(118, 118 + 40).trim();
        record200.amountCalculated = rec200.substring(158, 158 + 11).trim();

        record200.manufacturerCatalogNumber = rec200.substring(169, 169 + 32).trim();
        record200.fundCenter = rec200.substring(201, 201 + 6).trim();
        record200.unitOfPurchaseQuantity = convertToEdiQuantity(rec200.substring(207, 207 + 10).trim());

        record200.cognizanceCode = rec200.substring(217, 217 + 3).trim();
        record200.projectCode = rec200.substring(220, 220 + 3).trim();
        record200.adviceCode = rec200.substring(223, 223 + 2).trim();
        record200.demandCode = rec200.substring(225, 225 + 1).trim();
        record200.distributionCode = rec200.substring(226, 226 + 3).trim();
        record200.priorityCode = rec200.substring(229, 229 + 2).trim();
        record200.requiredDeliveryDate = rec200.substring(231, 231 + 10).trim();
        record200.elementOfResourceCode = rec200.substring(241, 241 + 8).trim();
        record200.signalCode = rec200.substring(249, 249 + 1).trim();
        record200.fundCode = rec200.substring(250, 250 + 2).trim();
        record200.supplementaryAddress = rec200.substring(252, 252 + 6).trim();
        record200.accountingRequirementsCode = rec200.substring(258, 258 + 1).trim();
        record200.federalSupplyClass = rec200.substring(259, 259 + 4).trim();
        record200.primarySource = rec200.substring(263, 263 + 40).trim();
        record200.modelNumber = rec200.substring(303, 303 + 16).trim();
        record200.expenseCenter = rec200.substring(319, 319 + 11).trim();
        record200.contractTypeCode = rec200.substring(330, 330 + 3).trim();

        return record200;
    }

    public Record200 parseRecord200ForEdi861(String rec200) {
        Record200 record200 = new Record200();

        if (rec200.length() < 299) {
            rec200 = StringUtil.safeRightPad(rec200, 299, " ");
        }

        record200.transactionCode = rec200.substring(3, 3 + 3).trim();
        record200.dueInQuantity = convertToEdiQuantity(rec200.substring(6, 6 + 5).trim());
        record200.sourceOfSupplyTypeCode = rec200.substring(11, 11 + 3).trim();
        record200.materialCatalogCode = rec200.substring(14, 14 + 5).trim();
        record200.typeItemId = rec200.substring(19, 19 + 32).trim();
        record200.unitOfPurchaseCode = rec200.substring(51, 51 + 2).trim();
        record200.receivedQuantity = convertToEdiQuantity(rec200.substring(53, 53 + 6).trim());
        record200.materialManagementServiceFundCode = rec200.substring(59, 59 + 1).trim();
        record200.longItemDescription = rec200.substring(60, 60 + 78).trim();
        record200.opCode = rec200.substring(138, 138 + 1).trim();
        record200.suffixCode = rec200.substring(139, 139 + 1).trim();
        record200.documentType = rec200.substring(140, 140 + 1).trim();
        record200.totalPrice = convertToEdiCurrency(rec200.substring(141, 141 + 10).trim());
        record200.elementOfResourceCode = rec200.substring(151, 151 + 4).trim();
        record200.documentNumber = rec200.substring(155, 155 + 15).trim();
        record200.contractNumber = rec200.substring(170, 170 + 25).trim();
        record200.callNumber = rec200.substring(195, 195 + 8).trim();
        record200.accountingRequirementsCode = rec200.substring(203, 203 + 1).trim();
        record200.piinAcrn = rec200.substring(204, 204 + 2).trim();
        record200.debitCreditIndicator = rec200.substring(206, 206 + 1).trim();
        record200.financialCode = rec200.substring(207, 207 + 10).trim();
        record200.transactionDate = rec200.substring(217, 217 + 8).trim();
        record200.fiscalYearObligation = rec200.substring(225, 225 + 8).trim();
        record200.expenseCenter = rec200.substring(233, 233 + 11).trim();
        record200.organizationId = rec200.substring(244, 244 + 6).trim();
        record200.customerReversalIndicator = rec200.substring(250, 250 + 1).trim();
        record200.stratTypeCode = rec200.substring(251, 251 + 3).trim();
        record200.wrmCode = rec200.substring(254, 254 + 1).trim();
        record200.sourceOfSupplyCode = rec200.substring(255, 255 + 3).trim();
        record200.refundCode = rec200.substring(258, 258 + 1).trim();
        record200.adviceCode = rec200.substring(259, 259 + 2).trim();
        record200.commodityClassName = rec200.substring(261, 261 + 1).trim();
        record200.premiumTransportationCode = rec200.substring(262, 262 + 1).trim();
        record200.purchaseOrderNumber = rec200.substring(263, 263 + 5).trim();
        record200.fastdataSosRic = rec200.substring(268, 268 + 10).trim();
        record200.amFundField = rec200.substring(278, 278 + 1).trim();
        record200.longCallNumber = rec200.substring(279, 279 + 19).trim();

        return record200;
    }

    public Record200 parseRecord200ForEdi864(String rec200) {
        Record200 record200 = new Record200();

        if (rec200.length() < 299) {
            rec200 = StringUtil.safeRightPad(rec200, 299, " ");
        }

        record200.recordType = rec200.substring(3, 3 + 1).trim();

        return record200;
    }


    public Record205 parseRecord205(String rec205) {
        Record205 record205 = new Record205();

        if (rec205.length() < 318) {
            rec205 = StringUtil.safeRightPad(rec205, 318, " ");
        }

        record205.materielCategoryStructureCode = rec205.substring(3, 3 + 5).trim();
        record205.manufacturerName = rec205.substring(8, 8 + 36).trim();
        record205.controlledItemInventoryCode = rec205.substring(44, 44 + 1).trim();
        record205.ndc = rec205.substring(45, 45 + 11).trim();
        record205.typeItemId = rec205.substring(56, 56 + 6).trim();
        record205.itemId = rec205.substring(62, 62 + 32).trim();
        record205.longItemDescription = rec205.substring(94, 94 + 200).trim();
        record205.packQuantity = rec205.substring(294, 294 + 8).trim();
        record205.baseUnitOfMeasureQuantity = rec205.substring(302, 302 + 13).trim();
        record205.baseUnitOfMeasureCode = rec205.substring(315, 315 + 2).trim();

        return record205;
    }


    public Record210 parseRecord210(String rec210) {
        Record210 record210 = new Record210();

        if (rec210.length() < 145) {
            rec210 = StringUtil.safeRightPad(rec210, 145, " ");
        }

        record210.accountingTransactionCode = rec210.substring(3, 3 + 3).trim();
        record210.expenseCenter = rec210.substring(6, 6 + 11).trim();
        record210.documentNumber = rec210.substring(17, 17 + 15).trim();
        record210.projectCode = rec210.substring(32, 32 + 6).trim();
        record210.materialCatelogCode = rec210.substring(38, 38 + 5).trim();
        record210.elementOfResource = rec210.substring(43, 43 + 8).trim();
        record210.accountingRequirementsCode = rec210.substring(51, 51 + 1).trim();
        record210.blockNumber = rec210.substring(52, 52 + 3).trim();
        record210.financialCode = rec210.substring(55, 55 + 10).trim();
        record210.sourceOfSupplyTypeCode = rec210.substring(65, 65 + 3).trim();
        record210.fundCode = rec210.substring(68, 68 + 2).trim();
        record210.projectCenter = rec210.substring(70, 70 + 11).trim();
        record210.itemId = rec210.substring(81, 81 + 15).trim();
        record210.stratTypeCode = rec210.substring(96, 96 + 3).trim();
        record210.wrmCode = rec210.substring(99, 99 + 1).trim();
        record210.transactionDate = rec210.substring(100, 100 + 8).trim();
        record210.commodityClass = rec210.substring(108, 108 + 1).trim();
        record210.stratStateCode = rec210.substring(109, 109 + 3).trim();
        record210.equipmentId = rec210.substring(112, 112 + 1).trim();
        record210.reversalIndicator = rec210.substring(113, 113 + 1).trim();
        record210.refundCode = rec210.substring(114, 114 + 1).trim();
        record210.unitOfSale = rec210.substring(115, 115 + 2).trim();
        record210.quantity = convertToEdiQuantity(rec210.substring(117, 117 + 6).trim());
        record210.oldUnitPrice = convertToEdiQuantity(rec210.substring(123, 123 + 10).trim());  // intentionally using convertToEdiQuantity here!
        record210.premiumTransportCode = rec210.substring(133, 133 + 1).trim();

        return record210;
    }

    public Record210 parseRecord210ForEdi821P(String rec210) {
        Record210 record210 = new Record210();


        if (rec210.length() < 31) {
            rec210 = StringUtil.safeRightPad(rec210, 31, " ");
        }


        record210.agencyQualifierCode = rec210.substring(3, 3 + 2).trim();
        record210.accountingType = rec210.substring(5, 5 + 4).trim();
        record210.issuingDepartment = rec210.substring(9, 9 + 2).trim();
        record210.transferDepartment = rec210.substring(11, 11 + 2).trim();
        record210.fiscalYear = rec210.substring(13, 13 + 1).trim();
        record210.basicSymbol = rec210.substring(14, 14 + 4).trim();
        record210.limit = rec210.substring(18, 18 + 4).trim();
        record210.fundCode = rec210.substring(22, 22 + 2).trim();
        record210.transactionType = rec210.substring(24, 24 + 3).trim();
        record210.eliminationCode = rec210.substring(27, 27 + 3).trim();

        return record210;
    }

    public Record210 parseRecord210ForMedsurge830(String rec210) {
        Record210 record210 = new Record210();

        if (rec210.length() < 54) {
            rec210 = StringUtil.safeRightPad(rec210, 54, " ");
        }

        record210.quantityType = rec210.substring(3, 3 + 3).trim();
        record210.estimatedMonthlyUsage = rec210.substring(6, 6 + 6).trim();
        record210.estimatedMonthlyUsage = String.valueOf(Integer.parseInt(record210.estimatedMonthlyUsage));

        return record210;
    }

    public Record210 parseRecord210ForEdi864(String rec210) {
        Record210 record210 = new Record210();


        if (rec210.length() < 260) {
            rec210 = StringUtil.safeRightPad(rec210, 260, " ");
        }

        record210.detailMessage = rec210.substring(3, 3 + 255).trim();

        return record210;
    }


    public Record225 parseRecord225Long(String rec225) {
        Record225 record225 = new Record225();

        if (rec225.length() < 275) {
            rec225 = StringUtil.safeRightPad(rec225, 275, " ");
        }

        record225.documentIdentifierCode = rec225.substring(3, 3 + 3).trim();
        record225.routingIdentifierCode = rec225.substring(6, 6 + 3).trim();
        record225.mediaStatusCode = rec225.substring(9, 9 + 1).trim();
        record225.itemIdentifierCode = rec225.substring(10, 10 + 32).trim();
        record225.unitOfSaleCode = rec225.substring(42, 42 + 2).trim();
        record225.quantity = convertToEdiQuantity(rec225.substring(44, 44 + 7).trim());

        record225.documentNumber = rec225.substring(51, 51 + 14).trim();
        record225.supplementalAddress = rec225.substring(65, 65 + 6).trim();
        record225.signalCode = rec225.substring(71, 71 + 1).trim();
        record225.fundCode = rec225.substring(72, 72 + 2).trim();
        record225.distributionCode = rec225.substring(74, 74 + 3).trim();
        record225.projectCode = rec225.substring(77, 77 + 3).trim();
        record225.priorityCode = rec225.substring(80, 80 + 2).trim();
        record225.unitPrice = convertToEdiCurrency(rec225.substring(82, 82 + 12).trim());

        record225.dateCreated = rec225.substring(94, 94 + 8).trim();
        record225.timeCreated = rec225.substring(102, 102 + 4).trim();
        record225.contractLineItemNumber = rec225.substring(106, 106 + 10).trim();
        record225.nationalStockNumber = rec225.substring(116, 116 + 15).trim();
        record225.purposeCode = rec225.substring(131, 131 + 1).trim();
        record225.finalReceiptIndicator = rec225.substring(132, 132 + 1).trim();
        record225.totalAmount = convertToEdiCurrency(rec225.substring(133, 133 + 12).trim());

        record225.purchaseCardAccountNumber = rec225.substring(145, 145 + 16).trim();
        record225.purchaseCardCallNumber = rec225.substring(161, 161 + 8).trim();
        record225.vendorReferenceNumber = rec225.substring(169, 169 + 15).trim();
        record225.shelfLifeCode = rec225.substring(184, 184 + 1).trim();
        record225.controlledItemCode = rec225.substring(185, 185 + 1).trim();
        record225.numberOfDICode = convertToEdiQuantity(rec225.substring(186, 186 + 10).trim());
        record225.contractNumber = rec225.substring(196, 196 + 25).trim();
        record225.callNumber = rec225.substring(221, 221 + 19).trim();
        record225.suffixCode = rec225.substring(240, 240 + 1).trim();
        record225.sourceOfSupplyCode = rec225.substring(241, 241 + 3).trim();
        record225.conditionCodeFrom = rec225.substring(244, 244 + 1).trim();
        record225.conditionCodeTo = rec225.substring(245, 245 + 1).trim();
        record225.typePhysicalInventoryCode = rec225.substring(246, 246 + 1).trim();
        record225.purchaseCardExpenseCenter = rec225.substring(247, 247 + 11).trim();
        record225.billingOfficialAccountNumber = rec225.substring(258, 258 + 16).trim();

        return record225;
    }

    public Record225 parseRecord225Short(String rec225) {
        Record225 record225 = new Record225();

        if (rec225.length() < 129) {
            rec225 = StringUtil.safeRightPad(rec225, 129, " ");
        }

        record225.documentIdentifierCode = rec225.substring(3, 3 + 3).trim();
        record225.routingIdentifierCode = rec225.substring(6, 6 + 3).trim();
        record225.mediaStatusCode = rec225.substring(9, 9 + 1).trim();
        record225.itemIdentifierCode = rec225.substring(10, 10 + 32).trim();
        record225.unitOfSaleCode = rec225.substring(42, 42 + 2).trim();
        record225.quantity = convertToEdiQuantity(rec225.substring(44, 44 + 5).trim());

        record225.documentNumber = rec225.substring(49, 49 + 14).trim();
        record225.demandCode = rec225.substring(63, 63 + 1).trim();
        record225.supplementalAddress = rec225.substring(64, 64 + 6).trim();
        record225.signalCode = rec225.substring(70, 70 + 1).trim();
        record225.fundCode = rec225.substring(71, 71 + 2).trim();
        record225.distributionCode = rec225.substring(73, 73 + 3).trim();

        record225.cognizanceCode = rec225.substring(76, 76 + 2).trim();
        record225.projectCode = rec225.substring(78, 78 + 3).trim();
        record225.priorityCode = rec225.substring(81, 81 + 2).trim();
        record225.adviceCode = rec225.substring(83, 83 + 2).trim();
        record225.unitPrice = convertToEdiCurrency(rec225.substring(85, 85 + 12).trim());
        record225.cageCode = rec225.substring(97, 97 + 5).trim();

        record225.dateCreated = rec225.substring(102, 102 + 8).trim();
        record225.requiredDeliveryDate = rec225.substring(110, 110 + 8).trim();
        record225.shippingDate = rec225.substring(118, 118 + 8).trim();
        record225.fundSource = rec225.substring(126, 126 + 1).trim();
        record225.fundType = rec225.substring(127, 127 + 1).trim();

        return record225;
    }

    public Record225 parseRecord225ForEdi511(String rec225) {
        Record225 record225 = new Record225();

        if (rec225.length() < 119) {
            rec225 = StringUtil.safeRightPad(rec225, 119, " ");
        }

        record225.documentIdentifierCode = rec225.substring(3, 3 + 3).trim();
        record225.routingIdentifierCode = rec225.substring(6, 6 + 3).trim();
        record225.mediaStatusCode = rec225.substring(9, 9 + 1).trim();
        record225.vendorReferenceNumber = rec225.substring(10, 32).trim();
        record225.unitOfSaleCode = rec225.substring(42, 42 + 2).trim();
        record225.quantity = convertToEdiQuantity(rec225.substring(44, 44 + 5).trim());
        record225.documentNumber = rec225.substring(49, 49 + 14).trim();
        record225.demandCode = rec225.substring(63, 63 + 1).trim();
        record225.supplementalAddress = rec225.substring(64, 64 + 6).trim();
        record225.signalCode = rec225.substring(70, 70 + 1).trim();
        record225.fundCode = rec225.substring(71, 71 + 2).trim();
        record225.distributionCode = rec225.substring(73, 73 + 3).trim();
        record225.cognizanceCode = rec225.substring(76, 76 + 2).trim();
        record225.projectCode = rec225.substring(78, 78 + 3).trim();
        record225.priorityCode = rec225.substring(81, 81 + 2).trim();
        record225.adviceCode = rec225.substring(83, 83 + 2).trim();
        record225.unitPrice = convertToEdiCurrency(rec225.substring(85, 85 + 12).trim());
        record225.cageCode = rec225.substring(97, 97 + 5).trim();
        record225.dateCreated = rec225.substring(102, 102 + 8);
        record225.requiredDeliveryDate = rec225.substring(110, 110 + 8).trim();

        return record225;
    }


    public Record225 parseRecord225ForWawf861(String rec225) {
        Record225 record225 = new Record225();

        if (rec225.length() < 54) {
            rec225 = StringUtil.safeRightPad(rec225, 54, " ");
        }

        record225.documentIdentifierCode = rec225.substring(3, 3 + 3).trim();
        record225.unitOfSaleCode = rec225.substring(6, 6 + 2).trim();
        record225.quantity = convertToEdiQuantity(rec225.substring(8, 8 + 6).trim());
        record225.contractLineItemNumber = rec225.substring(14, 14 + 10).trim();
        record225.numberOfRejectedUii = rec225.substring(24, 24 + 9).trim();
        record225.rejectedUiiUnitOfMeasure = rec225.substring(33, 33 + 2).trim();
        record225.shipmentAcceptanceDiscrepancyExplanationCode = rec225.substring(35, 35 + 3).trim();
        record225.documentNumber = rec225.substring(38, 38 + 14).trim();
        record225.signalCode = rec225.substring(52, 52 + 1).trim();

        return record225;
    }

    public Record230 parseRecord230(String rec230) {
        Record230 record230 = new Record230();

        if (rec230.length() < 272) {
            rec230 = StringUtil.safeRightPad(rec230, 272, " ");
        }

        record230.updateType = rec230.substring(3, 3 + 1).trim();
        record230.itemId = rec230.substring(4, 4 + 32).trim();
        record230.typeItemId = rec230.substring(36, 36 + 6).trim();
        record230.vendorItemNumber = rec230.substring(42, 42 + 32).trim();
        record230.manufacturerPartNumber = rec230.substring(74, 74 + 32).trim();
        record230.dapaNumber = rec230.substring(106, 106 + 30).trim();
        record230.elementOfResourceCode = rec230.substring(136, 136 + 8).trim();
        record230.oldItemId = rec230.substring(144, 144 + 32).trim();
        record230.shortItemDescription = rec230.substring(172, 176 + 40).trim();
        record230.manufacturerName = rec230.substring(216, 216 + 40).trim();
        record230.createdDate = rec230.substring(256, 256 + 8).trim();
        record230.preciousMetalsIndicator = rec230.substring(264, 264 + 1);
        record230.acquisitionAdviceCode = rec230.substring(265, 265 + 1).trim();
        record230.controlledItemInventoryCode = rec230.substring(266, 266 + 1).trim();
        record230.demilCode = rec230.substring(267, 267 + 1).trim();
        record230.sourceOfSupplyTypeCode = rec230.substring(268, 268 + 3).trim();

        return record230;
    }

    public Record232 parseRecord232(String rec232) {
        Record232 record232 = new Record232();

        if (rec232.length() < 28) {
            rec232 = StringUtil.safeRightPad(rec232, 28, " ");
        }

        record232.contractTypeCode = rec232.substring(3, 3 + 3).trim();
        record232.unitPrice = convertToEdiCurrency(rec232.substring(6, 6 + 12).trim());
        record232.ratio = convertToEdiQuantity(rec232.substring(18, 18 + 5).trim());
        record232.unitOfSaleCode = rec232.substring(23, 23 + 2).trim();
        record232.unitOfSaleGroupNumber = rec232.substring(25, 25 + 2).trim();

        return record232;
    }

    public Record235 parseRecord235ForWawf861(String rec235) {
        Record235 record235 = new Record235();

        if (rec235.length() < 54) {
            rec235 = StringUtil.safeRightPad(rec235, 54, " ");
        }

        record235.itemUniqueIdentificationNumber = rec235.substring(3, 3 + 50).trim();

        return record235;
    }



    public Record235 parseRecord235ForTdsValue(String rec235) {
        Record235 record235 = new Record235();

        if (rec235.length() < 18) {
            rec235 = StringUtil.safeRightPad(rec235, 18, " ");
        }

        double totalAmount = Double.parseDouble(rec235.substring(3, 3 + 14).trim());
        String tAmountString = String.valueOf(totalAmount).replace(".", "");

        if (tAmountString.length() < 3) {
            tAmountString = StringUtils.leftPad(tAmountString, 3,  "0");
        }

        record235.totalAmount = tAmountString;

        return record235;
    }

    public Record235 parseRecord235ForEdi511(String rec235) {
        Record235 record235 = new Record235();

        if (rec235.length() < 71) {
            rec235 = StringUtil.safeRightPad(rec235, 71, " ");
        }
        record235.customerId = rec235.substring(6, 6 + 3).trim();
        record235.vendorId = rec235.substring(38, 38 + 32).trim();

        return record235;
    }

    public Record235 parseRecord235(String rec235) {
        Record235 record235 = new Record235();

        if (rec235.length() < 24) {
            rec235 = StringUtil.safeRightPad(rec235, 24, " ");
        }

        record235.suffixCode = rec235.substring(3, 3 + 1).trim();
        record235.discrepencyCode = rec235.substring(22, 22 + 1).trim();

        return record235;
    }

    public Record235 parseRecord235ForEdi856S(String rec235) {
        Record235 record235 = this.parseRecord235(rec235);

        if (rec235.length() < 42) {
            rec235 = StringUtil.safeRightPad(rec235, 42, " ");
        }

        record235.shipmentMode = rec235.substring(23, 23 + 1).trim();
        record235.tcnGbl = rec235.substring(24, 24 + 17).trim();

        return record235;
    }

    public Record245 parseRecord245(String rec245) {
        Record245 record245 = new Record245();

        if (rec245.length() < 196) {
            rec245 = StringUtil.safeRightPad(rec245, 196, " ");
        }

        record245.longItemDescriptionPart1 = rec245.substring(3, 3 + 48).trim();
        record245.longItemDescriptionPart2 = rec245.substring(51, 51 + 48).trim();
        record245.longItemDescriptionPart3 = rec245.substring(99, 99 + 48).trim();
        record245.longItemDescriptionPart4 = rec245.substring(147, 147 + 48).trim();

        return record245;
    }

    private String removeLeadingZerosFromControlNumber(String controlNumber) {
        String returnControlNumber = controlNumber;

        for (int i = 0; i <= controlNumber.length(); i++) {
            String controlNumberChar = controlNumber.substring(i, i + 1);
            if (!controlNumberChar.equalsIgnoreCase("0")) {
                break;
            } else {
                returnControlNumber = returnControlNumber.replaceFirst("0", " ");
            }
        }

        return returnControlNumber.trim();
    }


    private String convertToEdiCurrency(String dollarValue) {
        String convertedDollarValue;
        MonetaryValue monetaryValue = new MonetaryValue(dollarValue, 2);
        if (monetaryValue.getBigDecimalVal().doubleValue() != 0.00) {
            convertedDollarValue = monetaryValue.divide(100, 2).toString();
            convertedDollarValue = convertedDollarValue.replace(".00", "");
            if (convertedDollarValue.contains(".") && convertedDollarValue.endsWith("0")) {
                convertedDollarValue = convertedDollarValue.substring(0, convertedDollarValue.length() - 1);
            }
        } else {
            convertedDollarValue = "0";
        }
        return convertedDollarValue;
    }

    private String convertToEdiQuantity(String intValue) {
        String returnValue = "";

        if (!StringUtil.isBlankOrNull(intValue)) {
            Integer qty = Integer.parseInt(intValue);
            returnValue = qty.toString();
        }

        return returnValue;
    }



}
