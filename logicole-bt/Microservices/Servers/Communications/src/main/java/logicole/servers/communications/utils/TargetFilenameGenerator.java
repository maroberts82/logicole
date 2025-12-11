package logicole.servers.communications.utils;

import logicole.common.general.util.DateUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.servers.communications.business.SequenceManager;

import java.text.SimpleDateFormat;
import java.util.Date;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class TargetFilenameGenerator {
    @Inject
    private DateUtil dateUtil;
    @Inject
    private SequenceManager sequenceManager;

    public String getTargetFilenameForGFEBS(String documentType, String orgIdentifier, String orgId) {
        return "IGFEBS-"
            + documentType
            + "-"
            + orgIdentifier
            + getDayOfYearAndSequenceFileExtention(orgId, true);
    }

    public String getTargetFilenameForDLATSUser(String documentFormat, String dlatsUserId, String orgId) {
        String systemName = "I";

        if (dlatsUserId.endsWith("_mil") || dlatsUserId.endsWith("-O")) {
            if (documentFormat.equalsIgnoreCase("XML")) {
                systemName = "IXML";
            } else if (documentFormat.equalsIgnoreCase("MILS")) {
                systemName = "IMILS";
            }
        }

        return systemName
            + dlatsUserId
            + getDayOfYearAndSequenceFileExtention(orgId, true);
    }

    public String getTargetFilenameForSABRS(String documentType, String orgIdentifier) {
        if (documentType.equalsIgnoreCase("OBG")) {
            documentType = "821";
        } else if (documentType.equalsIgnoreCase("RCP")) {
            documentType = "861";
        }

        return "ISABRS"
            + "-"
            + documentType
            + "-"
            + orgIdentifier
            + ".TXT";
    }

    public String getTargetFilenameForECAT(String documentFormat, String orgIdentifier, String orgId) {
        return (!StringUtil.isBlankOrNull(documentFormat)
            && (documentFormat.equalsIgnoreCase("XML")) ? "IXML" : "IECAT")
            + orgIdentifier
            + getDayOfYearAndSequenceFileExtention(orgId, true);
    }

    public String getTargetFilenameForSPS(String orgIdentifier, String orgId) {
        return "ISPS"
            + "-"
            + orgIdentifier
            + getDayOfYearAndSequenceFileExtention(orgId, true);
    }

    public String getTargetFilenameForMaximo(String orgIdentifier, String orgId) {
        return "FMWR"
            + orgIdentifier
            + getDayOfYearAndSequenceFileExtention(orgId, true);
    }

    public String getTargetFilenameForDEAMS(String fileType, String orgIdentifier, String orgId) {
        return "IDEAMS"
            + "-"
            + fileType
            + "-"
            + orgIdentifier
            + getDayOfYearAndSequenceFileExtention(orgId, true);
    }

    public String getTargetFilenameForIUI(String orgIdentifier) {
        SimpleDateFormat fourDigitYearFormat = new SimpleDateFormat("yyyy");
        SimpleDateFormat twoDigitHourFormat = new SimpleDateFormat("hh");
        SimpleDateFormat twoDigitMinuteFormat = new SimpleDateFormat("mm");
        SimpleDateFormat twoDigitSecondFormat = new SimpleDateFormat("ss");
        Date currentDate = dateUtil.getCurrentUTCDate();

        return "IUID"
            + "-"
            + orgIdentifier
            + "-"
            + fourDigitYearFormat.format(currentDate)
            + get3DigitDayOfYear()
            + twoDigitHourFormat.format(currentDate)
            + twoDigitMinuteFormat.format(currentDate)
            + twoDigitSecondFormat.format(currentDate);
    }

    public String getTargetFilenameForATS() {
        SimpleDateFormat fourDigitYearFormat = new SimpleDateFormat("yyyy");
        SimpleDateFormat twoDigitMonthFormat = new SimpleDateFormat("MM");
        SimpleDateFormat twoDigitDayFormat = new SimpleDateFormat("dd");
        SimpleDateFormat twoDigitHourFormat = new SimpleDateFormat("hh");
        SimpleDateFormat twoDigitMinuteFormat = new SimpleDateFormat("mm");
        SimpleDateFormat twoDigitSecondFormat = new SimpleDateFormat("ss");
        Date currentDate = dateUtil.getCurrentUTCDate();

        return "DMLSS_Equip_Ident_"
            + fourDigitYearFormat.format(currentDate)
            + twoDigitMonthFormat.format(currentDate)
            + twoDigitDayFormat.format(currentDate)
            + twoDigitHourFormat.format(currentDate)
            + twoDigitMinuteFormat.format(currentDate)
            + twoDigitSecondFormat.format(currentDate)
            + ".xml";
    }

    public String getDayOfYearAndSequenceFileExtention(String orgId, boolean includePeriod) {
        return (includePeriod ? "." : "")
            + get3DigitDayOfYear()
            + SequenceUtil.formattedLongToFixedLengthString(sequenceManager
            .getNextSequenceForOrgId(orgId, null)
            .sequence, 3);
    }

    public String get3DigitDayOfYear() {
        SimpleDateFormat threeDigitDayOfYearFormat = new SimpleDateFormat("DDD");
        Date currentDate = dateUtil.getCurrentUTCDate();

        return threeDigitDayOfYearFormat.format(currentDate);
    }

    public String getTargetFilenameForReachback(String receiverIdentifier,
                                                String senderIdentifier,
                                                String senderNodeId,
                                                String serviceId) {
        return "I" + serviceId + "RB_"
                + receiverIdentifier
                + "-"
                + get3DigitDayOfYear()
                + "_"
                + SequenceUtil.formattedLongToFixedLengthString(sequenceManager
                .getNextSequenceForOrgId(senderNodeId, null).sequence, 3)
                + ".XML_"
                + senderIdentifier;
    }
}
