package logicole.servers.communications.business.translation.utility;

import logicole.common.datamodels.communications.EdiConstants;
import logicole.common.datamodels.communications.x12.X12DataFieldRecord;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.common.datamodels.communications.x12.X12Document;
import logicole.common.datamodels.communications.x12.X12Segment;
import logicole.servers.communications.business.translation.datamodel.TranslationError;
import logicole.servers.communications.dao.X12DataFieldCommunicationsDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;
import java.util.Objects;

@ApplicationScoped
public class EdiValidationManager extends BaseManager {
    @Inject
    private X12CodeTableManager x12CodeTableManager;
    @Inject
    private X12DataFieldCommunicationsDao x12DataFieldCommunicationsDao;

    private static final String TRANSLATION_ERROR_INVALID = "%s data element (%s) is invalid";
    private static final String MISSING_DATA_ELEMENT_MESSAGE = "%s data element is missing";
    private static final String BCH_SEGMENT_STRING = "BCH segment";
    private static final String MISSING_SEGMENT_MESSAGE = "%s is missing";
    private X12DataFieldRecord f66Record;
    private X12DataFieldRecord f91Record;
    private X12DataFieldRecord f92Record;
    private X12DataFieldRecord f98Record;
    private X12DataFieldRecord f128Record;
    private X12DataFieldRecord f143Record;
    private X12DataFieldRecord f176Record;
    private X12DataFieldRecord f181Record;
    private X12DataFieldRecord f235Record;
    private X12DataFieldRecord f236Record;
    private X12DataFieldRecord f305Record;
    private X12DataFieldRecord f306Record;
    private X12DataFieldRecord f309Record;
    private X12DataFieldRecord f346Record;
    private X12DataFieldRecord f349Record;
    private X12DataFieldRecord f353Record;
    private X12DataFieldRecord f355Record;
    private X12DataFieldRecord f365Record;
    private X12DataFieldRecord f366Record;
    private X12DataFieldRecord f374Record;
    private X12DataFieldRecord f426Record;
    private X12DataFieldRecord f432Record;
    private X12DataFieldRecord f473Record;
    private X12DataFieldRecord f478Record;
    private X12DataFieldRecord f479Record;
    private X12DataFieldRecord f481Record;
    private X12DataFieldRecord f521Record;
    private X12DataFieldRecord f522Record;
    private X12DataFieldRecord f559Record;
    private X12DataFieldRecord f587Record;
    private X12DataFieldRecord f640Record;
    private X12DataFieldRecord f668Record;
    private X12DataFieldRecord f670Record;
    private X12DataFieldRecord f673Record;
    private X12DataFieldRecord f680Record;
    private X12DataFieldRecord f681Record;
    private X12DataFieldRecord f715Record;
    private X12DataFieldRecord f717Record;
    private X12DataFieldRecord f735Record;
    private X12DataFieldRecord f755Record;
    private X12DataFieldRecord f847Record;
    private X12DataFieldRecord f962Record;
    private X12DataFieldRecord f1073Record;
    private X12DataFieldRecord f1196Record;
    private X12DataFieldRecord f1250Record;
    private X12DataFieldRecord f1270Record;
    private X12DataFieldRecord f1300Record;

    @Override
    protected void addInitializationRoutines() {
        f66Record = x12DataFieldCommunicationsDao.getX12DataFieldByName("F66");
        f91Record = x12DataFieldCommunicationsDao.getX12DataFieldByName("F91");
        f92Record = x12DataFieldCommunicationsDao.getX12DataFieldByName("F92");
        f98Record = x12DataFieldCommunicationsDao.getX12DataFieldByName("F98");
        f128Record = x12DataFieldCommunicationsDao.getX12DataFieldByName("F128");
        f143Record = x12DataFieldCommunicationsDao.getX12DataFieldByName("F143");
        f176Record = x12DataFieldCommunicationsDao.getX12DataFieldByName("F176");
        f181Record = x12DataFieldCommunicationsDao.getX12DataFieldByName("F181");
        f235Record = x12DataFieldCommunicationsDao.getX12DataFieldByName("F235");
        f236Record = x12DataFieldCommunicationsDao.getX12DataFieldByName("F236");
        f305Record = x12DataFieldCommunicationsDao.getX12DataFieldByName("F305");
        f306Record = x12DataFieldCommunicationsDao.getX12DataFieldByName("F306");
        f309Record = x12DataFieldCommunicationsDao.getX12DataFieldByName("F309");
        f346Record = x12DataFieldCommunicationsDao.getX12DataFieldByName("F346");
        f349Record = x12DataFieldCommunicationsDao.getX12DataFieldByName("F349");
        f353Record = x12DataFieldCommunicationsDao.getX12DataFieldByName("F353");
        f355Record = x12DataFieldCommunicationsDao.getX12DataFieldByName("F355");
        f365Record = x12DataFieldCommunicationsDao.getX12DataFieldByName("F365");
        f366Record = x12DataFieldCommunicationsDao.getX12DataFieldByName("F366");
        f374Record = x12DataFieldCommunicationsDao.getX12DataFieldByName("F374");
        f426Record = x12DataFieldCommunicationsDao.getX12DataFieldByName("F426");
        f432Record = x12DataFieldCommunicationsDao.getX12DataFieldByName("F432");
        f473Record = x12DataFieldCommunicationsDao.getX12DataFieldByName("F473");
        f478Record = x12DataFieldCommunicationsDao.getX12DataFieldByName("F478");
        f479Record = x12DataFieldCommunicationsDao.getX12DataFieldByName("F479");
        f481Record = x12DataFieldCommunicationsDao.getX12DataFieldByName("F481");
        f521Record = x12DataFieldCommunicationsDao.getX12DataFieldByName("F521");
        f522Record = x12DataFieldCommunicationsDao.getX12DataFieldByName("F522");
        f559Record = x12DataFieldCommunicationsDao.getX12DataFieldByName("F559");
        f587Record = x12DataFieldCommunicationsDao.getX12DataFieldByName("F587");
        f640Record = x12DataFieldCommunicationsDao.getX12DataFieldByName("F640");
        f670Record = x12DataFieldCommunicationsDao.getX12DataFieldByName("F670");
        f668Record = x12DataFieldCommunicationsDao.getX12DataFieldByName("F668");
        f673Record = x12DataFieldCommunicationsDao.getX12DataFieldByName("F673");
        f680Record = x12DataFieldCommunicationsDao.getX12DataFieldByName("F680");
        f681Record = x12DataFieldCommunicationsDao.getX12DataFieldByName("F681");
        f715Record = x12DataFieldCommunicationsDao.getX12DataFieldByName("F715");
        f717Record = x12DataFieldCommunicationsDao.getX12DataFieldByName("F717");
        f735Record = x12DataFieldCommunicationsDao.getX12DataFieldByName("F735");
        f755Record = x12DataFieldCommunicationsDao.getX12DataFieldByName("F755");
        f847Record = x12DataFieldCommunicationsDao.getX12DataFieldByName("F847");
        f962Record = x12DataFieldCommunicationsDao.getX12DataFieldByName("F962");
        f1073Record = x12DataFieldCommunicationsDao.getX12DataFieldByName("F1073");
        f1196Record = x12DataFieldCommunicationsDao.getX12DataFieldByName("F1196");
        f1250Record = x12DataFieldCommunicationsDao.getX12DataFieldByName("F1250");
        f1270Record = x12DataFieldCommunicationsDao.getX12DataFieldByName("F1270");
        f1300Record = x12DataFieldCommunicationsDao.getX12DataFieldByName("F1300");
    }

    public boolean validateEdiDocument(X12Document doc, List<TranslationError> translationErrors) {
        boolean isValid = true;
        String[] requiredSegments = new String[] {
            EdiConstants.ISA_SEGMENT,
            EdiConstants.ST_SEGMENT,
            EdiConstants.SE_SEGMENT,
            EdiConstants.IEA_SEGMENT,
        };

        if (doc != null) {
            for (String requiredSegment : requiredSegments) {
                if (!doc.containsSegment(requiredSegment)) {
                    String msg = "Missing Required '" + requiredSegment + "' Segment.";
                    translationErrors.add(createMissingSegmentError(msg));
                    isValid = false;
                }
            }

            List<X12Segment> segments = doc.getSegments();
            if (!isaControlNumbersMatch(segments)) {
                String msg = "ISA/IEA Control Numbers must match.";
                TranslationError error = new TranslationError();
                error.errorMessage = msg;
                error.location = "IEA02";
                error.originalData = getIsaControlNumber(segments);
                error.valueInError = getIeaControlNumber(segments);
                translationErrors.add(error);
                isValid = false;
            }
            if (!gsControlNumbersMatch(segments)) {
                String msg = "GS/GE Control Numbers must match.";
                TranslationError error = new TranslationError();
                error.errorMessage = msg;
                error.location = "GE02";
                error.originalData = getGsControlNumber(segments);
                error.valueInError = getGeControlNumber(segments);
                translationErrors.add(error);
                isValid = false;
            }

            isValid = validateSt01DataElement(segments, translationErrors, isValid);

            if (!stControlNumbersMatch(segments)) {
                String msg = "ST/SE Control Numbers must match.";
                TranslationError error = new TranslationError();
                error.errorMessage = msg;
                error.location = "ST02";
                error.originalData = getStControlNumber(segments);
                error.valueInError = getSeControlNumber(segments);
                translationErrors.add(error);
                isValid = false;
            }
            if (!stSegmentCountIsCorrect(segments)) {
                String msg = "Number of Included Segments Value is wrong.";
                TranslationError error = new TranslationError();
                error.errorMessage = msg;
                error.location = "SE01";
                error.originalData = getSeSegmentCount(segments);
                error.valueInError = numberOfSegmentsWithinStGroup(segments);
                translationErrors.add(error);
                isValid = false;
            }
        }

        return isValid;
    }

    private TranslationError createMissingSegmentError(String errorMessage) {
        TranslationError error = new TranslationError();
        error.errorMessage = errorMessage;
        error.location = "";
        error.originalData = "";
        error.valueInError = "";
        return error;
    }

    private boolean isaControlNumbersMatch(List<X12Segment> segments) {
        String isaControlNumber = getIsaControlNumber(segments);
        String ieaControlNumber = getIeaControlNumber(segments);
        boolean valuesMatch = true;
        if ((isaControlNumber != null) && (ieaControlNumber != null)) {
            valuesMatch = isaControlNumber.equalsIgnoreCase(ieaControlNumber);
        }
        return valuesMatch;
    }

    private String getIsaControlNumber(List<X12Segment> segments) {
        String controlNumber = null;
        X12Segment isaSegment = getSegment(segments, EdiConstants.ISA_SEGMENT);
        if (isaSegment != null) {
            controlNumber = isaSegment.lookupElement("ISA13");
        }
        return controlNumber;
    }

    private String getIeaControlNumber(List<X12Segment> segments) {
        String controlNumber = null;
        X12Segment isaSegment = getSegment(segments, EdiConstants.IEA_SEGMENT);
        if (isaSegment != null) {
            controlNumber = isaSegment.lookupElement("IEA02");
        }
        return controlNumber;
    }

    private boolean gsControlNumbersMatch(List<X12Segment> segments) {
        String gsControlNumber = getGsControlNumber(segments);
        String geControlNumber = getGeControlNumber(segments);
        boolean valuesMatch = true;
        if ((gsControlNumber != null) && (geControlNumber != null)) {
            valuesMatch = gsControlNumber.equalsIgnoreCase(geControlNumber);
        }
        return valuesMatch;
    }

    private String getGsControlNumber(List<X12Segment> segments) {
        String controlNumber = null;
        X12Segment isaSegment = getSegment(segments, EdiConstants.GS_SEGMENT);
        if (isaSegment != null) {
            controlNumber = isaSegment.lookupElement("GS06");
        }
        return controlNumber;
    }

    private String getGeControlNumber(List<X12Segment> segments) {
        String controlNumber = null;
        X12Segment isaSegment = getSegment(segments, EdiConstants.GE_SEGMENT);
        if (isaSegment != null) {
            controlNumber = isaSegment.lookupElement("GE02");
        }
        return controlNumber;
    }

    private boolean stControlNumbersMatch(List<X12Segment> segments) {
        String stControlNumber = getStControlNumber(segments);
        String seControlNumber = getSeControlNumber(segments);
        boolean valuesMatch = true;
        if ((stControlNumber != null) && (seControlNumber != null)) {
            valuesMatch = stControlNumber.equalsIgnoreCase(seControlNumber);
        }
        return valuesMatch;
    }

    private String getStControlNumber(List<X12Segment> segments) {
        String controlNumber = null;
        X12Segment stSegment = getSegment(segments, EdiConstants.ST_SEGMENT);
        if (stSegment != null) {
            controlNumber = stSegment.lookupElement("ST02");
        }
        return controlNumber;
    }

    private String getSeControlNumber(List<X12Segment> segments) {
        String controlNumber = null;
        X12Segment seSegment = getSegment(segments, EdiConstants.SE_SEGMENT);
        if (seSegment != null) {
            controlNumber = seSegment.lookupElement("SE02");
        }
        return controlNumber;
    }

    private boolean stSegmentCountIsCorrect(List<X12Segment> segments) {
        String seValue = getSeSegmentCount(segments);
        String segmentCount = numberOfSegmentsWithinStGroup(segments);
        boolean valuesMatch = true;
        if ((seValue != null) && (segmentCount != null)) {
            valuesMatch = seValue.equalsIgnoreCase(segmentCount);
        }
        return valuesMatch;
    }

    private String getSeSegmentCount(List<X12Segment> segments) {
        String val = null;
        X12Segment seSegment = getSegment(segments, EdiConstants.SE_SEGMENT);
        if (seSegment != null) {
            val = seSegment.lookupElement("SE01");
        }
        return val;
    }

    private String numberOfSegmentsWithinStGroup(List<X12Segment> segments) {
        int count = 0;
        boolean foundStSegment = false;
        if (segments != null) {
            for (int i = 0; i < segments.size(); i++) {
                X12Segment segment = segments.get(i);
                if (segment.getSegmentName().equalsIgnoreCase(EdiConstants.ST_SEGMENT)) {
                    foundStSegment = true;
                }
                if (segment.getSegmentName().equalsIgnoreCase(EdiConstants.SE_SEGMENT)) {
                    count++;
                    break;
                }
                if (foundStSegment) {
                    count++;
                }
            }
        }
        return (Integer.toString(count));
    }

    private X12Segment getSegment(List<X12Segment> segments, String segmentName) {
        X12Segment foundSegment = null;
        if (segments != null) {
            for (X12Segment segment : segments) {
                if (segment.getSegmentName().equalsIgnoreCase(segmentName)) {
                    foundSegment = segment;
                    break;
                }
            }
        }
        return foundSegment;
    }

    private boolean validateSt01DataElement(List<X12Segment> segments,
                                            List<TranslationError> translationErrors,
                                            boolean validState) {
        boolean isValid = true;
        X12Segment stSegment = getSegment(segments, EdiConstants.ST_SEGMENT);
        String stSegmentString = "ST segment";

        if (Objects.isNull(stSegment)) {
            String msg = "ST segment is missing.";
            TranslationError error = new TranslationError();
            error.errorMessage = msg;
            error.location = stSegmentString;
            error.originalData = "";
            error.valueInError = stSegmentString;
            translationErrors.add(error);
            isValid = false;
        } else {
            String st01 = stSegment.lookupElement("ST01");
            String msg = "ST01 data value is not an accepted EDI document type.";

            if (!x12CodeTableManager.isCodeValid(
                st01, f143Record.minLength, f143Record.maxLength, X12CodeTableSet1.codeTableF143)) {
                TranslationError error = new TranslationError();
                error.errorMessage = msg;
                error.location = stSegmentString;
                error.originalData = stSegment.getCurrentSegmentBuffer("^", ">");
                error.valueInError = "ST01";
                translationErrors.add(error);
                isValid = false;
            }
        }

        if (isValid) {
            isValid = validState;
        }

        return isValid;
    }

    public void validateBegSegment(X12Segment begSegment, TranslationErrorUtility errorUtility) {
        final String begSegmentString = "BEG segment";
        final String beg01String = "BEG01";
        final String beg02String = "BEG02";
        final String beg01 = begSegment.lookupElement(beg01String);
        final String beg02 = begSegment.lookupElement(beg02String);

        if (!begSegment.getElements().isEmpty()) {
            if (StringUtil.isBlankOrNull(beg01)) {
                errorUtility.addTranslationError(String.format(MISSING_DATA_ELEMENT_MESSAGE, beg01String),
                    begSegmentString, beg01String,
                    begSegment.getCurrentSegmentBuffer("^", ">"));
            } else {
                if (!x12CodeTableManager.isCodeValid(
                    beg01, f353Record.minLength, f353Record.maxLength, X12CodeTableSet2.codeTableF353)) {
                    errorUtility.addTranslationError(String.format("BEG01 data element code (%s) is invalid", beg01),
                        begSegmentString, beg01String,
                        begSegment.getCurrentSegmentBuffer("^", ">"));
                }
            }

            if (StringUtil.isBlankOrNull(beg02)) {
                errorUtility.addTranslationError(String.format(MISSING_DATA_ELEMENT_MESSAGE, beg02String),
                    begSegmentString, beg02String,
                    begSegment.getCurrentSegmentBuffer("^", ">"));
            } else {
                if (!x12CodeTableManager.isCodeValid(
                    beg02, f92Record.minLength, f92Record.maxLength, X12CodeTableSet1.codeTableF92)) {
                    errorUtility.addTranslationError(String.format("BEG02 data element code (%s) is invalid", beg02),
                        begSegmentString, beg02String,
                        begSegment.getCurrentSegmentBuffer("^", ">"));
                }
            }

            validateBeg03040507DataElements(begSegment, errorUtility);
        } else {
            errorUtility.addTranslationError(String.format(MISSING_SEGMENT_MESSAGE, begSegmentString),
                begSegmentString, begSegmentString,
                begSegment.getCurrentSegmentBuffer("^", ">"));
        }
    }

    private void validateBeg03040507DataElements(X12Segment begSegment, TranslationErrorUtility errorUtility) {
        final String begSegmentString = "BEG segment";
        final String beg03String = "BEG03";
        final String beg04String = "BEG04";
        final String beg05String = "BEG05";
        final String beg07String = "BEG07";
        final String beg03 = begSegment.lookupElement(beg03String);
        final String beg04 = begSegment.lookupElement(beg04String);
        final String beg05 = begSegment.lookupElement(beg05String);
        final String beg07 = begSegment.lookupElement(beg07String);

        if (StringUtil.isBlankOrNull(beg03)) {
            errorUtility.addTranslationError(String.format(MISSING_DATA_ELEMENT_MESSAGE, beg03String),
                begSegmentString, beg03String,
                begSegment.getCurrentSegmentBuffer("^", ">"));
        }

        if (StringUtil.isBlankOrNull(beg04)) {
            errorUtility.addTranslationError(String.format(MISSING_DATA_ELEMENT_MESSAGE, beg04String),
                begSegmentString, beg04String,
                begSegment.getCurrentSegmentBuffer("^", ">"));
        }

        if (StringUtil.isBlankOrNull(beg05)) {
            errorUtility.addTranslationError(String.format(MISSING_DATA_ELEMENT_MESSAGE, beg05String),
                begSegmentString, beg05String,
                begSegment.getCurrentSegmentBuffer("^", ">"));
        }

        if (!StringUtil.isBlankOrNull(beg07) && !x12CodeTableManager.isCodeValid(
            beg07, f587Record.minLength, f587Record.maxLength, X12CodeTableSet1.codeTableF587)) {
            errorUtility.addTranslationError(String.format(TRANSLATION_ERROR_INVALID, beg07String, beg07),
                begSegmentString, beg07String,
                begSegment.getCurrentSegmentBuffer("^", ">"));
        }
    }

    public void validateBraSegment(X12Segment braSegment, TranslationErrorUtility errorUtility) {
        final String braSegmentString = "BRA segment";
        final String bra03String = "BRA03";
        final String bra01 = braSegment.lookupElement("BRA01");
        final String bra02 = braSegment.lookupElement("BRA02");
        final String bra03 = braSegment.lookupElement(bra03String);
        final String bra04 = braSegment.lookupElement("BRA04");

        if (!braSegment.getElements().isEmpty()) {
            if (StringUtil.isBlankOrNull(bra01)) {
                errorUtility.addTranslationError("BRA01 data element is missing",
                    braSegmentString, "BRA01",
                    braSegment.getCurrentSegmentBuffer("^", ">"));
            }
            if (StringUtil.isBlankOrNull(bra02)) {
                errorUtility.addTranslationError("BRA02 data element is missing",
                    braSegmentString, "BRA02",
                    braSegment.getCurrentSegmentBuffer("^", ">"));
            }
            if (StringUtil.isBlankOrNull(bra03)) {
                errorUtility.addTranslationError("BRA03 data element is missing",
                    braSegmentString, bra03String,
                    braSegment.getCurrentSegmentBuffer("^", ">"));
            } else {
                if (!x12CodeTableManager.isCodeValid(
                    bra03, f353Record.minLength, f353Record.maxLength, X12CodeTableSet2.codeTableF353)) {
                    errorUtility.addTranslationError(String.format(TRANSLATION_ERROR_INVALID, bra03String, bra03),
                        braSegmentString, bra03String,
                        braSegment.getCurrentSegmentBuffer("^", ">"));
                }

                validateBra04(braSegment, braSegmentString, bra04, errorUtility);
            }
        }
    }

    private void validateBra04(X12Segment braSegment,
                               String braSegmentString,
                               String bra04,
                               TranslationErrorUtility errorUtility) {
        final String bra04String = "BRA04";

        if (StringUtil.isBlankOrNull(bra04)) {
            errorUtility.addTranslationError("BRA04 data element is missing",
                braSegmentString, bra04String,
                braSegment.getCurrentSegmentBuffer("^", ">"));
        } else {
            if (!x12CodeTableManager.isCodeValid(
                bra04, f962Record.minLength, f962Record.maxLength, X12CodeTableSet2.codeTableF962)) {
                errorUtility.addTranslationError(String.format(TRANSLATION_ERROR_INVALID, bra04String, bra04),
                    braSegmentString, bra04String,
                    braSegment.getCurrentSegmentBuffer("^", ">"));
            }
        }
    }

    public void validateRefSegment(X12Segment refSegment, TranslationErrorUtility errorUtility) {
        final String ref01String = "REF01";
        final String refSegmentString = "REF segment";
        final String ref01 = refSegment.lookupElement(ref01String);

        if (!refSegment.getElements().isEmpty()) {
            if (StringUtil.isBlankOrNull(ref01)) {
                errorUtility.addTranslationError("REF01 data element is missing",
                    refSegmentString, ref01String,
                    refSegment.getCurrentSegmentBuffer("^", ">"));
            } else {
                if (!x12CodeTableManager.isCodeValid(
                    ref01, f128Record.minLength, f128Record.maxLength, X12CodeTableSet2.codeTableF128)) {
                    errorUtility.addTranslationError(String.format(TRANSLATION_ERROR_INVALID, ref01String, ref01),
                        refSegmentString, ref01String,
                        refSegment.getCurrentSegmentBuffer("^", ">"));
                }
            }
        }
    }

    public void validatePerSegment(X12Segment perSegment, TranslationErrorUtility errorUtility) {
        final String perSegmentString = "PER segment";
        final String per01String = "PER01";
        final String per01 = perSegment.lookupElement(per01String);

        if (!perSegment.getElements().isEmpty()) {
            if (StringUtil.isBlankOrNull(per01)) {
                errorUtility.addTranslationError("PER01 data element is missing",
                    perSegmentString, per01String,
                    perSegment.getCurrentSegmentBuffer("^", ">"));
            } else {
                if (!x12CodeTableManager.isCodeValid(
                    per01, f366Record.minLength, f366Record.maxLength, X12CodeTableSet2.codeTableF366)) {
                    errorUtility.addTranslationError(String.format(TRANSLATION_ERROR_INVALID, per01String, per01),
                        perSegmentString, per01String,
                        perSegment.getCurrentSegmentBuffer("^", ">"));
                }
            }

            validatePerSegmentCodeAndCodeData(perSegment, errorUtility, "PER03", "PER04");
            validatePerSegmentCodeAndCodeData(perSegment, errorUtility, "PER05", "PER06");
            validatePerSegmentCodeAndCodeData(perSegment, errorUtility, "PER07", "PER08");
        }
    }

    private void validatePerSegmentCodeAndCodeData(X12Segment perSegment,
                                                   TranslationErrorUtility errorUtility,
                                                   String code,
                                                   String codeData) {
        final String perSegmentString = "PER segment";
        final String codeValue = perSegment.lookupElement(code);
        final String codeDataValue = perSegment.lookupElement(codeData);

        if (StringUtil.isBlankOrNull(codeValue) && !StringUtil.isBlankOrNull(codeDataValue)) {
            errorUtility.addTranslationError(String.format(MISSING_DATA_ELEMENT_MESSAGE, code),
                perSegmentString, code,
                perSegment.getCurrentSegmentBuffer("^", ">"));
        } else if (StringUtil.isBlankOrNull(codeDataValue) && !StringUtil.isBlankOrNull(codeValue)) {
            errorUtility.addTranslationError(String.format(MISSING_DATA_ELEMENT_MESSAGE, codeData),
                perSegmentString, codeData,
                perSegment.getCurrentSegmentBuffer("^", ">"));
        } else {
            if (!StringUtil.isBlankOrNull(codeValue) && !x12CodeTableManager.isCodeValid(
                codeValue, f365Record.minLength, f365Record.maxLength, X12CodeTableSet2.codeTableF365)) {
                errorUtility.addTranslationError(String.format(TRANSLATION_ERROR_INVALID, code, codeValue),
                    perSegmentString, code,
                    perSegment.getCurrentSegmentBuffer("^", ">"));
            }
        }
    }

    public void validateDtmSegment(X12Segment dtmSegment, TranslationErrorUtility errorUtility) {
        final String dtmSegmentString = "DTM segment";
        final String dtm01String = "DTM01";
        final String dtm05String = "DTM05";
        final String dtm01 = dtmSegment.lookupElement(dtm01String);
        final String dtm02 = dtmSegment.lookupElement("DTM02");
        final String dtm05 = dtmSegment.lookupElement(dtm05String);
        final String dtm06 = dtmSegment.lookupElement("DTM06");

        if (!dtmSegment.getElements().isEmpty()) {
            if (StringUtil.isBlankOrNull(dtm01)) {
                errorUtility.addTranslationError("DTM01 data element is missing",
                    dtmSegmentString, dtm01String,
                    dtmSegment.getCurrentSegmentBuffer("^", ">"));
            } else {
                if (!x12CodeTableManager.isCodeValid(
                    dtm01, f374Record.minLength, f374Record.maxLength, X12CodeTableSet2.codeTableF374)) {
                    errorUtility.addTranslationError(String.format(TRANSLATION_ERROR_INVALID, dtm01String, dtm01),
                        dtmSegmentString, dtm01String,
                        dtmSegment.getCurrentSegmentBuffer("^", ">"));
                }
            }

            if (StringUtil.isBlankOrNull(dtm02)) {
                errorUtility.addTranslationError("DTM02 data element is missing",
                    dtmSegmentString, "DTM02",
                    dtmSegment.getCurrentSegmentBuffer("^", ">"));
            }

            validateDtm05DataElement(dtmSegment, dtmSegmentString, dtm05String, dtm05, dtm06, errorUtility);
        }
    }

    private void validateDtm05DataElement(X12Segment dtmSegment,
                                          String dtmSegmentString,
                                          String dtm05String,
                                          String dtm05,
                                          String dtm06,
                                          TranslationErrorUtility errorUtility) {
        if (!StringUtil.isBlankOrNull(dtm05)) {
            if (!x12CodeTableManager.isCodeValid(
                dtm05, f1250Record.minLength, f1250Record.maxLength, X12CodeTableSet2.codeTableF1250)) {
                errorUtility.addTranslationError(String.format(TRANSLATION_ERROR_INVALID, dtm05String, dtm05),
                    dtmSegmentString, dtm05String,
                    dtmSegment.getCurrentSegmentBuffer("^", ">"));
            }

            if (StringUtil.isBlankOrNull(dtm06)) {
                errorUtility.addTranslationError("DTM06 data element is missing",
                    dtmSegmentString, "DTM06",
                    dtmSegment.getCurrentSegmentBuffer("^", ">"));
            }
        }
    }

    public void validatePrfSegment(X12Segment prfSegment, TranslationErrorUtility errorUtility) {
        final String prf01 = prfSegment.lookupElement("PRF01");

        if (!prfSegment.getElements().isEmpty()
            && StringUtil.isBlankOrNull(prf01)) {
                errorUtility.addTranslationError("PRF01 data element is missing",
                    "PRF segment", "PRF01",
                    prfSegment.getCurrentSegmentBuffer("^", ">"));

        }
    }

    public void validateBrSegment(X12Segment brSegment, TranslationErrorUtility errorUtility) {
        final String brSegmentString = "BR segment";
        final String br01String = "BR01";
        final String br02String = "BR02";
        final String br03String = "BR03";
        final String br06String = "BR06";
        final String br01 = brSegment.lookupElement(br01String);
        final String br02 = brSegment.lookupElement(br02String);
        final String br03 = brSegment.lookupElement(br03String);
        final String br06 = brSegment.lookupElement(br06String);

        if (!brSegment.getElements().isEmpty()) {
            if (StringUtil.isBlankOrNull(br01)) {
                errorUtility.addTranslationError(String.format(MISSING_DATA_ELEMENT_MESSAGE, br01String),
                    brSegmentString, br01String,
                    brSegment.getCurrentSegmentBuffer("^", ">"));
            } else {
                if (!x12CodeTableManager.isCodeValid(
                    br01, f353Record.minLength, f353Record.maxLength, X12CodeTableSet2.codeTableF353)) {
                    errorUtility.addTranslationError(String.format(TRANSLATION_ERROR_INVALID, br01String, br01),
                        brSegmentString, br01String,
                        brSegment.getCurrentSegmentBuffer("^", ">"));
                }
            }

            if (StringUtil.isBlankOrNull(br02)) {
                errorUtility.addTranslationError(String.format(MISSING_DATA_ELEMENT_MESSAGE, br02String),
                        brSegmentString, br02String,
                        brSegment.getCurrentSegmentBuffer("^", ">"));
            } else {

                if (!x12CodeTableManager.isCodeValid(
                        br02, f640Record.minLength, f640Record.maxLength, X12CodeTableSet1.codeTableF640)) {
                    errorUtility.addTranslationError(String.format(TRANSLATION_ERROR_INVALID, br02String, br02),
                            brSegmentString, br02String,
                            brSegment.getCurrentSegmentBuffer("^", ">"));
                }
            }

            if (StringUtil.isBlankOrNull(br03)) {
                errorUtility.addTranslationError(String.format(MISSING_DATA_ELEMENT_MESSAGE, br03String),
                        brSegmentString, br03String,
                        brSegment.getCurrentSegmentBuffer("^", ">"));
            }

            if (!StringUtil.isBlankOrNull(br06) && !x12CodeTableManager.isCodeValid(
                br06, f306Record.minLength, f306Record.maxLength, X12CodeTableSet1.codeTableF306)) {
                errorUtility.addTranslationError(String.format(TRANSLATION_ERROR_INVALID, br06String, br06),
                    brSegmentString, br06String,
                    brSegment.getCurrentSegmentBuffer("^", ">"));
            }
        } else {
            errorUtility.addTranslationError(String.format(MISSING_SEGMENT_MESSAGE,brSegmentString),
                    brSegmentString, "BR", "");

        }
    }

    public void validateN1Segment(X12Segment n1Segment, TranslationErrorUtility errorUtility) {
        final String n1SegmentString = "N1 segment";
        final String n101 = n1Segment.lookupElement("N101");
        final String n103 = n1Segment.lookupElement("N103");
        final String n106 = n1Segment.lookupElement("N106");

        if (!n1Segment.getElements().isEmpty()) {
            if (!StringUtil.isBlankOrNull(n101)
                && !x12CodeTableManager.isCodeValid(
                n101, f98Record.minLength, f98Record.maxLength, X12CodeTableSet1.codeTableF98)) {
                errorUtility.addTranslationError(String.format("N101 data element code (%s) is invalid", n101),
                    n1SegmentString, "N101",
                    n1Segment.getCurrentSegmentBuffer("^", ">"));
            }

            if (!StringUtil.isBlankOrNull(n103)
                && !x12CodeTableManager.isCodeValid(
                n103, f66Record.minLength, f66Record.maxLength, X12CodeTableSet1.codeTableF66)) {
                errorUtility.addTranslationError(String.format("N103 data element code (%s) is invalid", n103),
                    n1SegmentString, "N103",
                    n1Segment.getCurrentSegmentBuffer("^", ">"));
            }

            if (!StringUtil.isBlankOrNull(n106)
                && !x12CodeTableManager.isCodeValid(
                n106, f98Record.minLength, f98Record.maxLength, X12CodeTableSet1.codeTableF98)) {
                errorUtility.addTranslationError(String.format("N106 data element code (%s) is invalid", n106),
                    n1SegmentString, "N106",
                    n1Segment.getCurrentSegmentBuffer("^", ">"));
            }
        }
    }

    public void validateLqSegment(X12Segment lqSegment, TranslationErrorUtility errorUtility) {
        final String lq01 = lqSegment.lookupElement("LQ01");
        final String lq02 = lqSegment.lookupElement("LQ02");

        if (!lqSegment.getElements().isEmpty()
            && !StringUtil.isBlankOrNull(lq01)) {
            if (!StringUtil.isBlankOrNull(lq02)) {
                if (!x12CodeTableManager.isCodeValid(
                    lq01, f1270Record.minLength, f1270Record.maxLength, X12CodeTableSet2.codeTableF1270)) {
                    errorUtility.addTranslationError(String.format("LQ01 data element code (%s) is invalid", lq01),
                        "LQ segment", "LQ01",
                        lqSegment.getCurrentSegmentBuffer("^", ">"));
                }
            } else {
                errorUtility.addTranslationError("LQ02 data element is missing",
                    "LQ segment", "LQ02",
                    lqSegment.getCurrentSegmentBuffer("^", ">"));
            }
        }
    }

    public void validateLinSegment(X12Segment linSegment, TranslationErrorUtility errorUtility) {
        if (!linSegment.getElements().isEmpty()) {
            performLinSegmentValidation(linSegment, errorUtility);
        }
    }

    private void performLinSegmentValidation(X12Segment linSegment, TranslationErrorUtility errorUtility) {
        final String linSegmentString = "LIN segment";
        final String lin02 = linSegment.lookupElement("LIN02");
        final String lin04 = linSegment.lookupElement("LIN04");
        final String lin06 = linSegment.lookupElement("LIN06");
        final String lin08 = linSegment.lookupElement("LIN08");
        final String lin10 = linSegment.lookupElement("LIN10");
        final String lin12 = linSegment.lookupElement("LIN12");

        if (!StringUtil.isBlankOrNull(lin02)
            && !x12CodeTableManager.isCodeValid(
            lin02, f235Record.minLength, f235Record.maxLength, X12CodeTableSet2.codeTableF235)) {
            errorUtility.addTranslationError(String.format("LIN02 data element code (%s) is invalid", lin02),
                linSegmentString, "LIN02",
                linSegment.getCurrentSegmentBuffer("^", ">"));
        }

        if (!StringUtil.isBlankOrNull(lin04)
            && !x12CodeTableManager.isCodeValid(
            lin04, f235Record.minLength, f235Record.maxLength, X12CodeTableSet2.codeTableF235)) {
            errorUtility.addTranslationError(String.format("LIN04 data element code (%s) is invalid", lin04),
                linSegmentString, "LIN04",
                linSegment.getCurrentSegmentBuffer("^", ">"));
        }

        if (!StringUtil.isBlankOrNull(lin06)
            && !x12CodeTableManager.isCodeValid(
            lin06, f235Record.minLength, f235Record.maxLength, X12CodeTableSet2.codeTableF235)) {
            errorUtility.addTranslationError(String.format("LIN06 data element code (%s) is invalid", lin06),
                linSegmentString, "LIN06",
                linSegment.getCurrentSegmentBuffer("^", ">"));
        }

        if (!StringUtil.isBlankOrNull(lin08)
            && !x12CodeTableManager.isCodeValid(
            lin08, f235Record.minLength, f235Record.maxLength, X12CodeTableSet2.codeTableF235)) {
            errorUtility.addTranslationError(String.format("LIN08 data element code (%s) is invalid", lin08),
                linSegmentString, "LIN08",
                linSegment.getCurrentSegmentBuffer("^", ">"));
        }

        if (!StringUtil.isBlankOrNull(lin10)
            && !x12CodeTableManager.isCodeValid(
            lin10, f235Record.minLength, f235Record.maxLength, X12CodeTableSet2.codeTableF235)) {
            errorUtility.addTranslationError(String.format("LIN10 data element code (%s) is invalid", lin10),
                linSegmentString, "LIN10",
                linSegment.getCurrentSegmentBuffer("^", ">"));
        }

        if (!StringUtil.isBlankOrNull(lin12)
            && !x12CodeTableManager.isCodeValid(
            lin12, f235Record.minLength, f235Record.maxLength, X12CodeTableSet2.codeTableF235)) {
            errorUtility.addTranslationError(String.format("LIN12 data element code (%s) is invalid", lin12),
                linSegmentString, "LIN12",
                linSegment.getCurrentSegmentBuffer("^", ">"));
        }
    }

    public void validateCtpSegment(X12Segment ctpSegment, TranslationErrorUtility errorUtility) {
        final String ctp02 = ctpSegment.lookupElement("CTP02");

        if (!ctpSegment.getElements().isEmpty()
            && (!StringUtil.isBlankOrNull(ctp02)
            && !x12CodeTableManager.isCodeValid(
            ctp02, f236Record.minLength, f236Record.maxLength, X12CodeTableSet2.codeTableF236))) {
            errorUtility.addTranslationError(String.format("CTP02 data element code (%s) is invalid", ctp02),
                "CTP segment", "CTP02",
                ctpSegment.getCurrentSegmentBuffer("^", ">"));
        }
    }

    public void validateBigSegment(X12Segment bigSegment, TranslationErrorUtility errorUtility) {
        final String big09String = "BIG09";
        final String big09 = bigSegment.lookupElement(big09String);

        if (!bigSegment.getElements().isEmpty()) {
            if ((!StringUtil.isBlankOrNull(big09)
                && !x12CodeTableManager.isCodeValid(
                big09, f306Record.minLength, f306Record.maxLength, X12CodeTableSet1.codeTableF306))) {
                errorUtility.addTranslationError(String.format(TRANSLATION_ERROR_INVALID, big09String, big09),
                    "BIG segment", big09String,
                    bigSegment.getCurrentSegmentBuffer("^", ">"));
            }
        } else {
            errorUtility.addTranslationError("Data for the BIG segment is missing",
                "BIG segment", big09String,
                bigSegment.getCurrentSegmentBuffer("^", ">"));
        }
    }

    public void validateW19Segment(X12Segment w19Segment, TranslationErrorUtility errorUtility) {
        String w1901 = w19Segment.lookupElement("W1901");
        String w1905 = w19Segment.lookupElement("W1905");

        if (!w19Segment.getElements().isEmpty()) {

            if (!StringUtil.isBlankOrNull(w1901)
                && !x12CodeTableManager.isCodeValid(
                w1901, f181Record.minLength, f181Record.maxLength, X12CodeTableSet2.codeTableF181)) {
                errorUtility.addTranslationError(String.format("W1901 data element code (%s) is invalid", w1901),
                    "W19 segment", "W1901",
                    w19Segment.getCurrentSegmentBuffer("^", ">"));
            }

            if (!StringUtil.isBlankOrNull(w1905)
                && !x12CodeTableManager.isCodeValid(
                w1905, f235Record.minLength, f235Record.maxLength, X12CodeTableSet2.codeTableF235)) {
                errorUtility.addTranslationError(String.format("W1905 data element code (%s) is invalid", w1905),
                    "W19 segment", "W1905",
                    w19Segment.getCurrentSegmentBuffer("^", ">"));
            }
        }
    }

    public void validateN9Segment(X12Segment n9Segment, TranslationErrorUtility errorUtility) {
        final String n901 = n9Segment.lookupElement("N901");

        if (!n9Segment.getElements().isEmpty()
            && !StringUtil.isBlankOrNull(n901)
            && !x12CodeTableManager.isCodeValid(
            n901, f128Record.minLength, f128Record.maxLength, X12CodeTableSet2.codeTableF128)) {
            errorUtility.addTranslationError(String.format("N901 data element code (%s) is invalid", n901),
                "N9 segment", "N901",
                n9Segment.getCurrentSegmentBuffer("^", ">"));
        }
    }

    public void validateG62Segment(X12Segment g62Segment, TranslationErrorUtility errorUtility) {
        final String g62SegmentString = "G62 Segment";
        final String g6201String = "G6201";
        final String g6201 = g62Segment.lookupElement(g6201String);
        final String g6202 = g62Segment.lookupElement("G6202");

        if (!g62Segment.getElements().isEmpty()) {
            if (!StringUtil.isBlankOrNull(g6201)) {
                if (StringUtil.isBlankOrNull(g6202)) {
                    errorUtility.addTranslationError("G6202 data element is required since G6201 is present",
                        g62SegmentString, "G6202",
                        g62Segment.getCurrentSegmentBuffer("^", ">"));
                } else {
                    if (!x12CodeTableManager.isCodeValid(
                        g6201, f432Record.minLength, f432Record.maxLength, X12CodeTableSet2.codeTableF432)) {
                        errorUtility.addTranslationError(String.format(TRANSLATION_ERROR_INVALID, g6201String, g6201),
                            g62SegmentString, g6201String,
                            g62Segment.getCurrentSegmentBuffer("^", ">"));
                    }
                }
            }

            validateG6202(g62Segment, g6201, g6202, errorUtility);
            validateG6203(g62Segment, errorUtility);
        }
    }

    private void validateG6202(X12Segment g62Segment, String g6201, String g6202, TranslationErrorUtility errorUtility) {
        if (!StringUtil.isBlankOrNull(g6202) && StringUtil.isBlankOrNull(g6201)) {
            errorUtility.addTranslationError("G6201 data element is required since G6202 is present",
                "G62 segment", "G6201",
                g62Segment.getCurrentSegmentBuffer("^", ">"));
        }
    }

    private void validateG6203(X12Segment g62Segment, TranslationErrorUtility errorUtility) {
        final String g62SegmentString = "G62 Segment";
        final String g6203String = "G6203";
        final String g6203 = g62Segment.lookupElement(g6203String);
        final String g6204 = g62Segment.lookupElement("G6204");

        if (!g62Segment.getElements().isEmpty()) {
            if (!StringUtil.isBlankOrNull(g6203)) {
                if (StringUtil.isBlankOrNull(g6204)) {
                    errorUtility.addTranslationError("G6204 data element is required since G6203 is present",
                        g62SegmentString, "G6204",
                        g62Segment.getCurrentSegmentBuffer("^", ">"));
                } else {
                    if (!x12CodeTableManager.isCodeValid(
                        g6203, f176Record.minLength, f176Record.maxLength, X12CodeTableSet2.codeTableF176)) {
                        errorUtility.addTranslationError(String.format(TRANSLATION_ERROR_INVALID, g6203String, g6203),
                            g62SegmentString, g6203String,
                            g62Segment.getCurrentSegmentBuffer("^", ">"));
                    }
                }
            }

            validateG6204(g62Segment, g6203, g6204, errorUtility);
        }
    }

    private void validateG6204(X12Segment g62Segment, String g6203, String g6204, TranslationErrorUtility errorUtility) {
        if (!StringUtil.isBlankOrNull(g6204) && StringUtil.isBlankOrNull(g6203)) {
            errorUtility.addTranslationError("G6203 data element is required since G6204 is present",
                "G62 segment", "G6203",
                g62Segment.getCurrentSegmentBuffer("^", ">"));
        }
    }

    public void validateAmtSegment(X12Segment amtSegment, TranslationErrorUtility errorUtility) {
        final String amtSegmentString = "AMT segment";
        final String amt01String = "AMT01";
        final String amt01 = amtSegment.lookupElement(amt01String);
        final String amt02 = amtSegment.lookupElement("AMT02");

        if (!amtSegment.getElements().isEmpty()) {
            if (StringUtil.isBlankOrNull(amt01)) {
                errorUtility.addTranslationError("AMT01 data element is missing",
                    amtSegmentString, amt01String,
                    amtSegment.getCurrentSegmentBuffer("^", ">"));
            } else {
                if (!x12CodeTableManager.isCodeValid(
                    amt01, f522Record.minLength, f522Record.maxLength, X12CodeTableSet1.codeTableF522)) {
                    errorUtility.addTranslationError(String.format(TRANSLATION_ERROR_INVALID, amt01String, amt01),
                        amtSegmentString, amt01String,
                        amtSegment.getCurrentSegmentBuffer("^", ">"));
                }
            }

            if (StringUtil.isBlankOrNull(amt02)) {
                errorUtility.addTranslationError("AMT02 data element is missing",
                    amtSegmentString, "AMT02",
                    amtSegment.getCurrentSegmentBuffer("^", ">"));
            }
        }
    }

    public void validateFa1Segment(X12Segment fa1Segment, TranslationErrorUtility errorUtility) {
        final String fa1SegmentString = "FA1 segment";
        final String fa101String = "FA101";
        final String fa102String = "FA102";
        final String fa101 = fa1Segment.lookupElement(fa101String);
        final String fa102 = fa1Segment.lookupElement(fa102String);

        if (!fa1Segment.getElements().isEmpty()) {
            if (StringUtil.isBlankOrNull(fa101)) {
                errorUtility.addTranslationError("FA101 data element is missing",
                    fa1SegmentString, fa101String,
                    fa1Segment.getCurrentSegmentBuffer("^", ">"));
            } else {
                if (!x12CodeTableManager.isCodeValid(
                    fa101, f559Record.minLength, f559Record.maxLength, X12CodeTableSet1.codeTableF559)) {
                    errorUtility.addTranslationError(String.format(TRANSLATION_ERROR_INVALID, fa101String, fa101),
                        fa1SegmentString, fa101String,
                        fa1Segment.getCurrentSegmentBuffer("^", ">"));
                }

                if (!StringUtil.isBlankOrNull(fa102) && !x12CodeTableManager.isCodeValid(
                    fa102, f1300Record.minLength, f1300Record.maxLength, X12CodeTableSet1.codeTableF1300)) {
                    errorUtility.addTranslationError(String.format(TRANSLATION_ERROR_INVALID, fa102String, fa102),
                        fa1SegmentString, fa102String,
                        fa1Segment.getCurrentSegmentBuffer("^", ">"));
                }
            }
        }
    }

    public void validateFa2Segment(X12Segment fa2Segment, TranslationErrorUtility errorUtility) {
        final String fa2SegmentString = "FA2 segment";
        final String fa201String = "FA201";
        final String fa201 = fa2Segment.lookupElement(fa201String);
        final String fa202 = fa2Segment.lookupElement("FA202");

        if (!fa2Segment.getElements().isEmpty()) {
            if (StringUtil.isBlankOrNull(fa201)) {
                errorUtility.addTranslationError("FA201 data element is missing",
                    fa2SegmentString, fa201String,
                    fa2Segment.getCurrentSegmentBuffer("^", ">"));
            } else {
                if (!x12CodeTableManager.isCodeValid(
                    fa201, f1196Record.minLength, f1196Record.maxLength, X12CodeTableSet2.codeTableF1196)) {
                    errorUtility.addTranslationError(String.format(TRANSLATION_ERROR_INVALID, fa201String, fa201),
                        fa2SegmentString, fa201String,
                        fa2Segment.getCurrentSegmentBuffer("^", ">"));
                }

                if (StringUtil.isBlankOrNull(fa202)) {
                    errorUtility.addTranslationError("FA202 data element is missing",
                        fa2SegmentString, "FA202",
                        fa2Segment.getCurrentSegmentBuffer("^", ">"));
                }
            }
        }
    }

    public void validateBfrSegment(X12Segment bfrSegment, TranslationErrorUtility errorUtility) {
        final String bfrSegmentString = "BFR segment";
        final String bfr01String = "BFR01";
        final String bfr01 = bfrSegment.lookupElement(bfr01String);
        final String bfr02 = bfrSegment.lookupElement("BFR02");
        final String bfr03 = bfrSegment.lookupElement("BFR03");

        if (!bfrSegment.getElements().isEmpty()) {
            if (StringUtil.isBlankOrNull(bfr01)) {
                errorUtility.addTranslationError("BFR01 data element is missing",
                    bfrSegmentString, bfr01String,
                    bfrSegment.getCurrentSegmentBuffer("^", ">"));
            } else if (StringUtil.isBlankOrNull(bfr02) && StringUtil.isBlankOrNull(bfr03)) {
                errorUtility.addTranslationError("BFR02 and BFR03 data elements are missing",
                    bfrSegmentString, "BFR segment",
                    bfrSegment.getCurrentSegmentBuffer("^", ">"));
            } else {
                if (!x12CodeTableManager.isCodeValid(
                    bfr01, f353Record.minLength, f353Record.maxLength, X12CodeTableSet2.codeTableF353)) {
                    errorUtility.addTranslationError(String.format(TRANSLATION_ERROR_INVALID, bfr01String, bfr01),
                        bfrSegmentString, bfr01String,
                        bfrSegment.getCurrentSegmentBuffer("^", ">"));
                }
            }
        }
    }

    public void validateFstSegment(X12Segment fstSegment, TranslationErrorUtility errorUtility) {
        final String fstSegmentString = "FST segment";
        final String fst01String = "FST01";
        final String fst02String = "FST02";
        final String fst01 = fstSegment.lookupElement(fst01String);
        final String fst02 = fstSegment.lookupElement(fst02String);

        if (!fstSegment.getElements().isEmpty()) {
            if (StringUtil.isBlankOrNull(fst01)) {
                errorUtility.addTranslationError("FST01 data element is missing",
                    fstSegmentString, fst01String,
                    fstSegment.getCurrentSegmentBuffer("^", ">"));
            }

            if (StringUtil.isBlankOrNull(fst02)) {
                errorUtility.addTranslationError("FST02 data element is missing",
                    fstSegmentString, fst02String,
                    fstSegment.getCurrentSegmentBuffer("^", ">"));
            }

            validateFst0304Segments(fstSegment, errorUtility);

        } else {
            if (!x12CodeTableManager.isCodeValid(
                fst02, f680Record.minLength, f680Record.maxLength, X12CodeTableSet1.codeTableF680)) {
                errorUtility.addTranslationError(String.format(TRANSLATION_ERROR_INVALID, fst01String, fst02),
                    fstSegmentString, fst02String,
                    fstSegment.getCurrentSegmentBuffer("^", ">"));
            }
        }
    }

    private void validateFst0304Segments(X12Segment fstSegment, TranslationErrorUtility errorUtility) {
        final String fstSegmentString = "FST segment";
        final String fst03String = "FST03";
        final String fst03 = fstSegment.lookupElement(fst03String);
        final String fst04 = fstSegment.lookupElement("FST04");

        if (StringUtil.isBlankOrNull(fst03)) {
            errorUtility.addTranslationError("FST03 data element is missing",
                fstSegmentString, fst03String,
                fstSegment.getCurrentSegmentBuffer("^", ">"));
        } else {
            if (!x12CodeTableManager.isCodeValid(
                fst03, f681Record.minLength, f681Record.maxLength, X12CodeTableSet2.codeTableF681)) {
                errorUtility.addTranslationError(String.format(TRANSLATION_ERROR_INVALID, fst03String, fst03),
                    fstSegmentString, fst03String,
                    fstSegment.getCurrentSegmentBuffer("^", ">"));
            }
        }

        if (StringUtil.isBlankOrNull(fst04)) {
            errorUtility.addTranslationError("FST04 data element is missing",
                fstSegmentString, "FST04",
                fstSegment.getCurrentSegmentBuffer("^", ">"));
        }
    }

    public void validateSdqSegment(X12Segment sdqSegment, TranslationErrorUtility errorUtility) {
        final String sdqSegmentString = "SDQ segment";
        final String sdq01String = "SDQ01";
        final String sdq01 = sdqSegment.lookupElement(sdq01String);
        final String sdq03 = sdqSegment.lookupElement("SDQ03");
        final String sdq04 = sdqSegment.lookupElement("SDQ04");

        if (!sdqSegment.getElements().isEmpty()) {
            if (StringUtil.isBlankOrNull(sdq01)) {
                errorUtility.addTranslationError("SDQ01 data element is missing",
                    sdqSegmentString, sdq01String,
                    sdqSegment.getCurrentSegmentBuffer("^", ">"));
            } else {
                if (!x12CodeTableManager.isCodeValid(
                    sdq01, f355Record.minLength, f355Record.maxLength, X12CodeTableSet2.codeTableF355)) {
                    errorUtility.addTranslationError(String.format(TRANSLATION_ERROR_INVALID, sdq01String, sdq01),
                        sdqSegmentString, sdq01String,
                        sdqSegment.getCurrentSegmentBuffer("^", ">"));
                }
            }

            if (StringUtil.isBlankOrNull(sdq03)) {
                errorUtility.addTranslationError("SDQ03 data element is missing",
                    sdqSegmentString, "SDQ03",
                    sdqSegment.getCurrentSegmentBuffer("^", ">"));
            }

            if (StringUtil.isBlankOrNull(sdq04)) {
                errorUtility.addTranslationError("SDQ04 data element is missing",
                    sdqSegmentString, "SDQ04",
                    sdqSegment.getCurrentSegmentBuffer("^", ">"));
            }
        }
    }

    public void validateManSegment(X12Segment manSegment, TranslationErrorUtility errorUtility) {
        final String manSegmentString = "MAN segment";
        final String man01String = "MAN01";
        final String man01 = manSegment.lookupElement(man01String);

        if (!manSegment.getElements().isEmpty()) {
            if (StringUtil.isBlankOrNull(man01)) {
                errorUtility.addTranslationError("MAN01 data element is missing",
                    manSegmentString, man01String,
                    manSegment.getCurrentSegmentBuffer("^", ">"));
            } else {
                if (!x12CodeTableManager.isCodeValid(
                    man01, f355Record.minLength, f355Record.maxLength, X12CodeTableSet2.codeTableF355)) {
                    errorUtility.addTranslationError(String.format(TRANSLATION_ERROR_INVALID, man01String, man01),
                        manSegmentString, man01String,
                        manSegment.getCurrentSegmentBuffer("^", ">"));
                }
            }
        }
    }

    public void validateRcdSegment(X12Segment rcdSegment, TranslationErrorUtility errorUtility) {
        final String rcd03String = "RCD03";

        if (!rcdSegment.getElements().isEmpty()) {
            final String rcd03 = rcdSegment.lookupElement(rcd03String);

            if (StringUtil.isBlankOrNull(rcd03)) {
                errorUtility.addTranslationError("RCD03 data element is missing",
                    "RCD segment", rcd03String,
                    rcdSegment.getCurrentSegmentBuffer("^", ">"));
            } else {
                if (!x12CodeTableManager.isCodeValid(
                    rcd03, f355Record.minLength, f355Record.maxLength, X12CodeTableSet2.codeTableF355)) {
                    errorUtility.addTranslationError(String.format(TRANSLATION_ERROR_INVALID, rcd03String, rcd03),
                        "RCD segment", rcd03String,
                        rcdSegment.getCurrentSegmentBuffer("^", ">"));
                }
            }
        }
    }

    public void validatePo1Segment(X12Segment po1Segment, TranslationErrorUtility errorUtility) {
        final String po1SegmentString = "PO1 segment";
        final String po103String = "PO103";
        final String po106String = "PO106";
        final String po107String = "PO107";
        final String po106 = po1Segment.lookupElement(po106String);
        final String po107 = po1Segment.lookupElement(po107String);

        if (!po1Segment.getElements().isEmpty()) {
            final String po103 = po1Segment.lookupElement(po103String);
            if (!StringUtil.isBlankOrNull(po103) && !x12CodeTableManager.isCodeValid(
                    po103, f355Record.minLength, f355Record.maxLength, X12CodeTableSet2.codeTableF355)) {
                errorUtility.addTranslationError(String.format(TRANSLATION_ERROR_INVALID, po103String, po103),
                        po1SegmentString, po103String,
                        po1Segment.getCurrentSegmentBuffer("^", ">"));
            }

            if (StringUtil.isBlankOrNull(po106)) {
                errorUtility.addTranslationError(String.format(MISSING_DATA_ELEMENT_MESSAGE, po106String),
                        po1SegmentString, po106String,
                        po1Segment.getCurrentSegmentBuffer("^", ">"));

            } else if (StringUtil.isBlankOrNull(po107)) {
                errorUtility.addTranslationError(String.format(MISSING_DATA_ELEMENT_MESSAGE, po107String),
                        po1SegmentString, po107String,
                        po1Segment.getCurrentSegmentBuffer("^", ">"));

            }

            if (!StringUtil.isBlankOrNull(po106) && !x12CodeTableManager.isCodeValid(
                    po106, f235Record.minLength, f235Record.maxLength, X12CodeTableSet2.codeTableF235)) {
                errorUtility.addTranslationError(String.format(TRANSLATION_ERROR_INVALID, po106String, po106),
                        po1SegmentString, po106String,
                        po1Segment.getCurrentSegmentBuffer("^", ">"));
            }
        } else {
            errorUtility.addTranslationError("PO1 segment is missing",
                    po1SegmentString, po1SegmentString, "");
        }
    }

    public void validatePo3Segment(X12Segment po3Segment, TranslationErrorUtility errorUtility) {
        final String po303String = "PO303";
        final String po307String = "PO307";

        if (!po3Segment.getElements().isEmpty()) {
            final String po303 = po3Segment.lookupElement(po303String);
            if (!StringUtil.isBlankOrNull(po303) && !x12CodeTableManager.isCodeValid(
                po303, f236Record.minLength, f236Record.maxLength, X12CodeTableSet2.codeTableF236)) {
                errorUtility.addTranslationError(String.format(TRANSLATION_ERROR_INVALID, po303String, po303),
                    "PO3 segment", po303String,
                    po3Segment.getCurrentSegmentBuffer("^", ">"));
            }

            final String po307 = po3Segment.lookupElement(po307String);
            if (!StringUtil.isBlankOrNull(po307) && !x12CodeTableManager.isCodeValid(
                po307, f355Record.minLength, f355Record.maxLength, X12CodeTableSet2.codeTableF355)) {
                errorUtility.addTranslationError(String.format(TRANSLATION_ERROR_INVALID, po307String, po307),
                    "PO3 segment", po307String,
                    po3Segment.getCurrentSegmentBuffer("^", ">"));
            }
        }
    }

    public void validatePidSegment(X12Segment pidSegment, TranslationErrorUtility errorUtility) {
        if (!pidSegment.getElements().isEmpty()) {
            final String pid01String = "PID01";
            final String pid01 = pidSegment.lookupElement(pid01String);
            if (!StringUtil.isBlankOrNull(pid01) && !x12CodeTableManager.isCodeValid(
                pid01, f349Record.minLength, f349Record.maxLength, X12CodeTableSet2.codeTableF349)) {
                errorUtility.addTranslationError(String.format(TRANSLATION_ERROR_INVALID, pid01String, pid01),
                    "PID segment", pid01String,
                    pidSegment.getCurrentSegmentBuffer("^", ">"));
            }
        }
    }

    public void validatePo4Segment(X12Segment po4Segment, TranslationErrorUtility errorUtility) {
        if (!po4Segment.getElements().isEmpty()) {
            final String po4SegmentString = "PO4 segment";
            final String po403String = "PO403";
            final String po403 = po4Segment.lookupElement(po403String);

            if (!StringUtil.isBlankOrNull(po403) && !x12CodeTableManager.isCodeValid(
                po403, f355Record.minLength, f355Record.maxLength, X12CodeTableSet2.codeTableF355)) {
                errorUtility.addTranslationError(String.format(TRANSLATION_ERROR_INVALID, po403String, po403),
                    po4SegmentString, po403String,
                    po4Segment.getCurrentSegmentBuffer("^", ">"));
            }
        }
    }

    public void validateBchSegment(X12Segment bchSegment, TranslationErrorUtility errorUtility) {
        final String bch01String = "BCH01";
        final String bch02String = "BCH02";
        final String bch01 = bchSegment.lookupElement(bch01String);
        final String bch02 = bchSegment.lookupElement(bch02String);

        if (!bchSegment.getElements().isEmpty()) {
            if (StringUtil.isBlankOrNull(bch01)) {
                errorUtility.addTranslationError(String.format(MISSING_DATA_ELEMENT_MESSAGE, bch01String),
                    BCH_SEGMENT_STRING, bch01String,
                    bchSegment.getCurrentSegmentBuffer("^", ">"));
            } else {
                if (!x12CodeTableManager.isCodeValid(
                    bch01, f353Record.minLength, f353Record.maxLength, X12CodeTableSet2.codeTableF353)) {
                    errorUtility.addTranslationError(String.format(TRANSLATION_ERROR_INVALID, bch01String, bch01),
                        BCH_SEGMENT_STRING, bch01String,
                        bchSegment.getCurrentSegmentBuffer("^", ">"));
                }
            }

            if (StringUtil.isBlankOrNull(bch02)) {
                errorUtility.addTranslationError(String.format(MISSING_DATA_ELEMENT_MESSAGE, bch02String),
                    BCH_SEGMENT_STRING, bch02String,
                    bchSegment.getCurrentSegmentBuffer("^", ">"));
            } else {
                if (!x12CodeTableManager.isCodeValid(
                    bch02, f92Record.minLength, f92Record.maxLength, X12CodeTableSet1.codeTableF92)) {
                    errorUtility.addTranslationError(String.format(TRANSLATION_ERROR_INVALID, bch02String, bch02),
                        BCH_SEGMENT_STRING, bch02String,
                        bchSegment.getCurrentSegmentBuffer("^", ">"));
                }
            }

            validateBch06DataElement(bchSegment, errorUtility);
            validateBch14And15DataElements(bchSegment, errorUtility);
        } else {
            errorUtility.addTranslationError(String.format(MISSING_SEGMENT_MESSAGE, BCH_SEGMENT_STRING),
                BCH_SEGMENT_STRING, BCH_SEGMENT_STRING, "");
        }
    }

    private void validateBch06DataElement(X12Segment bchSegment, TranslationErrorUtility errorUtility) {
        final String bch06String = "BCH06";
        final String bch06 = bchSegment.lookupElement(bch06String);

        if (StringUtil.isBlankOrNull(bch06)) {
            errorUtility.addTranslationError(String.format(MISSING_DATA_ELEMENT_MESSAGE, bch06String),
                BCH_SEGMENT_STRING, bch06String,
                bchSegment.getCurrentSegmentBuffer("^", ">"));
        }
    }

    private void validateBch14And15DataElements(X12Segment bchSegment, TranslationErrorUtility errorUtility) {
        final String bch14String = "BCH14";
        final String bch15String = "BCH15";
        final String bch14 = bchSegment.lookupElement(bch14String);
        final String bch15 = bchSegment.lookupElement(bch15String);

        if (!StringUtil.isBlankOrNull(bch14) && !x12CodeTableManager.isCodeValid(
            bch14, f587Record.minLength, f587Record.maxLength, X12CodeTableSet1.codeTableF587)) {
            errorUtility.addTranslationError(String.format(TRANSLATION_ERROR_INVALID, bch14String, bch14),
                BCH_SEGMENT_STRING, bch14String,
                bchSegment.getCurrentSegmentBuffer("^", ">"));
        }

        if (!StringUtil.isBlankOrNull(bch15) && !x12CodeTableManager.isCodeValid(
            bch15, f640Record.minLength, f640Record.maxLength, X12CodeTableSet1.codeTableF640)) {
            errorUtility.addTranslationError(String.format(TRANSLATION_ERROR_INVALID, bch15String, bch15),
                BCH_SEGMENT_STRING, bch15String,
                bchSegment.getCurrentSegmentBuffer("^", ">"));
        }
    }

    public void validatePocSegment(X12Segment pocSegment, TranslationErrorUtility errorUtility) {
        final String pocSegmentString = "POC segment";
        final String poc02String = "POC02";
        final String poc05String = "POC05";
        final String poc02 = pocSegment.lookupElement(poc02String);
        final String poc05 = pocSegment.lookupElement(poc05String);

        if (!pocSegment.getElements().isEmpty()) {
            if (!StringUtil.isBlankOrNull(poc02)) {
                if (!x12CodeTableManager.isCodeValid(
                    poc02, f670Record.minLength, f670Record.maxLength, X12CodeTableSet2.codeTableF670)) {
                    errorUtility.addTranslationError(String.format(TRANSLATION_ERROR_INVALID, poc02String, poc02),
                        pocSegmentString, poc02String,
                        pocSegment.getCurrentSegmentBuffer("^", ">"));
                }
            } else {
                errorUtility.addTranslationError(String.format(MISSING_DATA_ELEMENT_MESSAGE, poc02String),
                    pocSegmentString, poc02String,
                    pocSegment.getCurrentSegmentBuffer("^", ">"));
            }

            if (!StringUtil.isBlankOrNull(poc05) && !x12CodeTableManager.isCodeValid(
                poc05, f355Record.minLength, f355Record.maxLength, X12CodeTableSet2.codeTableF355)) {
                errorUtility.addTranslationError(String.format(TRANSLATION_ERROR_INVALID, poc05String, poc05),
                    pocSegmentString, poc05String,
                    pocSegment.getCurrentSegmentBuffer("^", ">"));
            }

            validatePoc08DataElement(pocSegment, errorUtility, pocSegmentString);
        } else {
            errorUtility.addTranslationError(String.format(MISSING_SEGMENT_MESSAGE, pocSegmentString),
                pocSegmentString, pocSegmentString, "");
        }
    }

    private void validatePoc08DataElement(X12Segment pocSegment, TranslationErrorUtility errorUtility, String pocSegmentString) {
        final String poc08String = "POC08";
        final String poc08 = pocSegment.lookupElement(poc08String);

        if (!StringUtil.isBlankOrNull(poc08) && !x12CodeTableManager.isCodeValid(
            poc08, f235Record.minLength, f235Record.maxLength, X12CodeTableSet2.codeTableF235)) {
            errorUtility.addTranslationError(String.format(TRANSLATION_ERROR_INVALID, poc08String, poc08),
                pocSegmentString, poc08String,
                pocSegment.getCurrentSegmentBuffer("^", ">"));
        }
    }

    public void validateW05Segment(X12Segment w05Segment, TranslationErrorUtility errorUtility) {
        final String w05SegmentString = "W05 segment";
        final String w0501String = "W0501";
        final String w0502String = "W0502";
        final String w0506String = "W0506";
        final String w0507String = "W0507";
        final String w0501 = w05Segment.lookupElement(w0501String);
        final String w0502 = w05Segment.lookupElement(w0502String);
        final String w0506 = w05Segment.lookupElement(w0506String);
        final String w0507 = w05Segment.lookupElement(w0507String);

        if (!w05Segment.getElements().isEmpty()) {
            if (StringUtil.isBlankOrNull(w0501)) {
                errorUtility.addTranslationError(String.format(MISSING_DATA_ELEMENT_MESSAGE, w0501String),
                    w05SegmentString, w0501String,
                    w05Segment.getCurrentSegmentBuffer("^", ">"));
            } else {
                if (!x12CodeTableManager.isCodeValid(
                    w0501, f473Record.minLength, f473Record.maxLength, X12CodeTableSet1.codeTableF473)) {
                    errorUtility.addTranslationError(String.format(TRANSLATION_ERROR_INVALID, w0501String, w0501),
                        w05SegmentString, w0501String,
                        w05Segment.getCurrentSegmentBuffer("^", ">"));
                }
            }

            if (StringUtil.isBlankOrNull(w0502)) {
                errorUtility.addTranslationError(String.format(MISSING_DATA_ELEMENT_MESSAGE, w0502String),
                    w05SegmentString, w0502String,
                    w05Segment.getCurrentSegmentBuffer("^", ">"));
            }

            if (!StringUtil.isBlankOrNull(w0506) && !x12CodeTableManager.isCodeValid(
                w0506, f640Record.minLength, f640Record.maxLength, X12CodeTableSet1.codeTableF640)) {
                errorUtility.addTranslationError(String.format(TRANSLATION_ERROR_INVALID, w0506String, w0506),
                    w05SegmentString, w0506String,
                    w05Segment.getCurrentSegmentBuffer("^", ">"));
            }

            validateW0507DataElement(w05Segment, errorUtility, w05SegmentString, w0507String, w0507);
        } else {
            errorUtility.addTranslationError(String.format(MISSING_SEGMENT_MESSAGE, w05SegmentString),
                w05SegmentString, w05SegmentString, "");
        }
    }

    private void validateW0507DataElement(X12Segment w05Segment,
                                          TranslationErrorUtility errorUtility,
                                          String w05SegmentString,
                                          String w0507String,
                                          String w0507) {

        if (!StringUtil.isBlankOrNull(w0507) && !x12CodeTableManager.isCodeValid(
            w0507, f640Record.minLength, f640Record.maxLength, X12CodeTableSet1.codeTableF306)) {
            errorUtility.addTranslationError(String.format(TRANSLATION_ERROR_INVALID, w0507String, w0507),
                w05SegmentString, w0507String,
                w05Segment.getCurrentSegmentBuffer("^", ">"));
        }
    }

    public void validateW01Segment(X12Segment w01Segment, TranslationErrorUtility errorUtility) {
        final String w01SegmentString = "W01 segment";
        final String w0101String = "W0101";
        final String w0102String = "W0102";
        final String w0104String = "W0104";
        final String w0101 = w01Segment.lookupElement(w0101String);
        final String w0102 = w01Segment.lookupElement(w0102String);
        final String w0104 = w01Segment.lookupElement(w0104String);

        if (!w01Segment.getElements().isEmpty()) {
            if (StringUtil.isBlankOrNull(w0101)) {
                errorUtility.addTranslationError(String.format(MISSING_DATA_ELEMENT_MESSAGE, w0101String),
                    w01SegmentString, w0101String,
                    w01Segment.getCurrentSegmentBuffer("^", ">"));
            }

            if (StringUtil.isBlankOrNull(w0102)) {
                errorUtility.addTranslationError(String.format(MISSING_DATA_ELEMENT_MESSAGE, w0102String),
                    w01SegmentString, w0102String,
                    w01Segment.getCurrentSegmentBuffer("^", ">"));
            } else {
                if (!x12CodeTableManager.isCodeValid(
                    w0102, f355Record.minLength, f355Record.maxLength, X12CodeTableSet2.codeTableF355)) {
                    errorUtility.addTranslationError(String.format(TRANSLATION_ERROR_INVALID, w0102String, w0102),
                        w01SegmentString, w0102String,
                        w01Segment.getCurrentSegmentBuffer("^", ">"));
                }
            }

            if (!StringUtil.isBlankOrNull(w0104) && !x12CodeTableManager.isCodeValid(
                w0104, f235Record.minLength, f235Record.maxLength, X12CodeTableSet2.codeTableF235)) {
                errorUtility.addTranslationError(String.format(TRANSLATION_ERROR_INVALID, w0104String, w0104),
                    w01SegmentString, w0104String,
                    w01Segment.getCurrentSegmentBuffer("^", ">"));
            }
        }
    }

    public void validateB2aSegment(X12Segment b2aSegment, TranslationErrorUtility errorUtility) {
        final String b2aSegmentString = "B2A segment";
        final String b2a01String = "B2A01";
        final String b2a02String = "B2A02";
        final String b2a01 = b2aSegment.lookupElement(b2a01String);
        final String b2a02 = b2aSegment.lookupElement(b2a02String);

        if (!b2aSegment.getElements().isEmpty()) {
            if (StringUtil.isBlankOrNull(b2a01)) {
                errorUtility.addTranslationError(String.format(MISSING_DATA_ELEMENT_MESSAGE, b2a01String),
                    b2aSegmentString, b2a01String,
                    b2aSegment.getCurrentSegmentBuffer("^", ">"));
            } else {
                if (!x12CodeTableManager.isCodeValid(
                    b2a01, f353Record.minLength, f353Record.maxLength, X12CodeTableSet2.codeTableF353)) {
                    errorUtility.addTranslationError(String.format(TRANSLATION_ERROR_INVALID, b2a01String, b2a01),
                        b2aSegmentString, b2a01String,
                        b2aSegment.getCurrentSegmentBuffer("^", ">"));
                }
            }

            if (!StringUtil.isBlankOrNull(b2a02)
                && !x12CodeTableManager.isCodeValid(
                b2a02, f346Record.minLength, f346Record.maxLength, X12CodeTableSet2.codeTableF346)) {
                errorUtility.addTranslationError(String.format(TRANSLATION_ERROR_INVALID, b2a02String, b2a02),
                    b2aSegmentString, b2a02String,
                    b2aSegment.getCurrentSegmentBuffer("^", ">"));
            }
        } else {
            errorUtility.addTranslationError(String.format(MISSING_SEGMENT_MESSAGE, b2aSegmentString),
                b2aSegmentString, b2aSegmentString, "");
        }
    }

    public void validateTrnSegment(X12Segment trnSegment, TranslationErrorUtility errorUtility) {
        final String trnSegmentString = "TRN segment";
        final String trn01String = "TRN01";
        final String trn01 = trnSegment.lookupElement(trn01String);

        if (!trnSegment.getElements().isEmpty()) {
            if (StringUtil.isBlankOrNull(trn01)) {
                errorUtility.addTranslationError(String.format(MISSING_DATA_ELEMENT_MESSAGE, trn01String),
                    trnSegmentString, trn01String,
                    trnSegment.getCurrentSegmentBuffer("^", ">"));
            } else {
                if (!x12CodeTableManager.isCodeValid(
                    trn01, f481Record.minLength, f481Record.maxLength, X12CodeTableSet2.codeTableF481)) {
                    errorUtility.addTranslationError(String.format(TRANSLATION_ERROR_INVALID, trn01String, trn01),
                        trnSegmentString, trn01String,
                        trnSegment.getCurrentSegmentBuffer("^", ">"));
                }
            }
        } else {
            errorUtility.addTranslationError(String.format(MISSING_SEGMENT_MESSAGE, trnSegmentString),
                trnSegmentString, trnSegmentString, "");
        }
    }

    public void validateTsuSegment(X12Segment tsuSegment, TranslationErrorUtility errorUtility) {
        final String tsu01String = "TSU01";
        final String tsu01 = tsuSegment.lookupElement(tsu01String);

        if (!tsuSegment.getElements().isEmpty() && !x12CodeTableManager.isCodeValid(
                tsu01, f1270Record.minLength, f1270Record.maxLength, X12CodeTableSet2.codeTableF1270)) {
                errorUtility.addTranslationError(String.format(TRANSLATION_ERROR_INVALID, tsu01String, tsu01),
                    "TSU segment", tsu01String,
                    tsuSegment.getCurrentSegmentBuffer("^", ">"));
        }
    }

    public void validateBiaSegment(X12Segment biaSegment, TranslationErrorUtility errorUtility) {
        final String biaSegmentString = "BIA segment";

        if (!biaSegment.getElements().isEmpty()) {
            final String bia01String = "BIA01";
            final String bia02String = "BIA02";
            final String bia01 = biaSegment.lookupElement(bia01String);
            final String bia02 = biaSegment.lookupElement(bia02String);

            if (!x12CodeTableManager.isCodeValid(
                bia01, f353Record.minLength, f353Record.maxLength, X12CodeTableSet2.codeTableF353)) {
                errorUtility.addTranslationError(String.format(TRANSLATION_ERROR_INVALID, bia01String, bia01),
                    biaSegmentString, bia01String,
                    biaSegment.getCurrentSegmentBuffer("^", ">"));
            }

            if (!x12CodeTableManager.isCodeValid(
                bia02, f755Record.minLength, f755Record.maxLength, X12CodeTableSet1.codeTableF755)) {
                errorUtility.addTranslationError(String.format(TRANSLATION_ERROR_INVALID, bia02String, bia02),
                    biaSegmentString, bia02String,
                    biaSegment.getCurrentSegmentBuffer("^", ">"));
            }
        } else {
            errorUtility.addTranslationError(String.format(MISSING_SEGMENT_MESSAGE, biaSegmentString),
                biaSegmentString, biaSegmentString, "");
        }
    }

    public void validateFirSegment(X12Segment firSegment, TranslationErrorUtility errorUtility) {
        final String fir01String = "FIR01";
        final String fir09String = "FIR09";
        final String fir01 = firSegment.lookupElement(fir01String);
        final String fir09 = firSegment.lookupElement(fir09String);

        if (!firSegment.getElements().isEmpty()) {
            if (!x12CodeTableManager.isCodeValid(
                fir01, f1270Record.minLength, f1270Record.maxLength, X12CodeTableSet2.codeTableF1270)) {
                errorUtility.addTranslationError(String.format(TRANSLATION_ERROR_INVALID, fir01String, fir01),
                    "FIR segment", fir01String,
                    firSegment.getCurrentSegmentBuffer("^", ">"));
            }

            if (!StringUtil.isBlankOrNull(fir09) && !x12CodeTableManager.isCodeValid(
                fir09, f478Record.minLength, f478Record.maxLength, X12CodeTableSet2.codeTableF478)) {
                errorUtility.addTranslationError(String.format(TRANSLATION_ERROR_INVALID, fir09String, fir09),
                    "FIR segment", fir09String,
                    firSegment.getCurrentSegmentBuffer("^", ">"));
            }
        }
    }

    public void validateNm1Segment(X12Segment nm1Segment, TranslationErrorUtility errorUtility) {
        final String nm101String = "NM101";
        final String nm101 = nm1Segment.lookupElement(nm101String);

        if (!nm1Segment.getElements().isEmpty() && !x12CodeTableManager.isCodeValid(
            nm101, f98Record.minLength, f98Record.maxLength, X12CodeTableSet1.codeTableF98)) {
            errorUtility.addTranslationError(String.format(TRANSLATION_ERROR_INVALID, nm101String, nm101),
                "NM1 segment", nm101String,
                nm1Segment.getCurrentSegmentBuffer("^", ">"));
        }
    }

    public void validateN4Segment(X12Segment n4Segment, TranslationErrorUtility errorUtility) {
        final String n405String = "N405";
        final String n405 = n4Segment.lookupElement(n405String);

        if (!n4Segment.getElements().isEmpty() && !StringUtil.isBlankOrNull(n405) && !x12CodeTableManager.isCodeValid(
            n405, f309Record.minLength, f309Record.maxLength, X12CodeTableSet1.codeTableF309)) {
            errorUtility.addTranslationError(String.format(TRANSLATION_ERROR_INVALID, n405String, n405),
                "N4 segment", n405String,
                n4Segment.getCurrentSegmentBuffer("^", ">"));
        }
    }

    public void validateBgnSegment(X12Segment bgnSegment, TranslationErrorUtility errorUtility) {
        final String bgn01String = "BGN01";
        final String bgn01 = bgnSegment.lookupElement(bgn01String);

        if (!bgnSegment.getElements().isEmpty() && !StringUtil.isBlankOrNull(bgn01) && !x12CodeTableManager.isCodeValid(
            bgn01, f353Record.minLength, f353Record.maxLength, X12CodeTableSet2.codeTableF353)) {
            errorUtility.addTranslationError(String.format(TRANSLATION_ERROR_INVALID, bgn01String, bgn01),
                "N4 segment", bgn01String,
                bgnSegment.getCurrentSegmentBuffer("^", ">"));
        }
    }

    public void validateBcdSegment(X12Segment bcdSegment, TranslationErrorUtility errorUtility) {
        if (!bcdSegment.getElements().isEmpty()) {
            final String bcd03String = "BCD03";
            final String bcd03 = bcdSegment.lookupElement(bcd03String);
            final String bcd05String = "BCD05";
            final String bcd05 = bcdSegment.lookupElement(bcd05String);

            if (!StringUtil.isBlankOrNull(bcd03) && !x12CodeTableManager.isCodeValid(
                bcd03, f305Record.minLength, f305Record.maxLength, X12CodeTableSet1.codeTableF305)) {
                errorUtility.addTranslationError(String.format(TRANSLATION_ERROR_INVALID, bcd03String, bcd03),
                    "BCD segment", bcd03String,
                    bcdSegment.getCurrentSegmentBuffer("^", ">"));
            }

            if (!StringUtil.isBlankOrNull(bcd05) && !x12CodeTableManager.isCodeValid(
                bcd05, f478Record.minLength, f478Record.maxLength, X12CodeTableSet2.codeTableF478)) {
                errorUtility.addTranslationError(String.format(TRANSLATION_ERROR_INVALID, bcd05String, bcd05),
                    "BCD segment", bcd05String,
                    bcdSegment.getCurrentSegmentBuffer("^", ">"));
            }
        }
    }

    public void validateBptSegment(X12Segment bptSegment, TranslationErrorUtility errorUtility) {
        final String bpt01String = "BPT01";
        final String bpt04String = "BPT04";
        final String bpt01 = bptSegment.lookupElement(bpt01String);
        final String bpt04 = bptSegment.lookupElement(bpt04String);

        if (!bptSegment.getElements().isEmpty()) {
            if (!x12CodeTableManager.isCodeValid(
                    bpt01, f353Record.minLength, f353Record.maxLength, X12CodeTableSet2.codeTableF353)) {
                errorUtility.addTranslationError(String.format(TRANSLATION_ERROR_INVALID, bpt01String, bpt01),
                        bpt01, bpt01String,
                        bptSegment.getCurrentSegmentBuffer("^", ">"));
            }

            if (!x12CodeTableManager.isCodeValid(
                    bpt04, f755Record.minLength, f755Record.maxLength, X12CodeTableSet1.codeTableF755)) {
                errorUtility.addTranslationError(String.format(TRANSLATION_ERROR_INVALID, bpt04String, bpt04),
                        bpt04, bpt04String,
                        bptSegment.getCurrentSegmentBuffer("^", ">"));
            }
        }
    }

    public void validateCddSegment(X12Segment cddSegment, TranslationErrorUtility errorUtility) {
        final String cddSegmentString = "CDD segment";
        final String cdd01 = cddSegment.lookupElement("CDD01");
        final String cdd02 = cddSegment.lookupElement("CDD02");
        final String cdd05 = cddSegment.lookupElement("CDD05");
        final String cdd08 = cddSegment.lookupElement("CDD08");

        if (!cddSegment.getElements().isEmpty()) {
            if (!StringUtil.isBlankOrNull(cdd01)
                && !x12CodeTableManager.isCodeValid(
                cdd01, f426Record.minLength, f426Record.maxLength, X12CodeTableSet1.codeTableF426)) {
                errorUtility.addTranslationError(String.format("CDD01 data element code (%s) is invalid", cdd01),
                    cddSegmentString, "CDD01",
                    cddSegment.getCurrentSegmentBuffer("^", ">"));
            }

            if (!StringUtil.isBlankOrNull(cdd02)
                && !x12CodeTableManager.isCodeValid(
                cdd02, f478Record.minLength, f478Record.maxLength, X12CodeTableSet2.codeTableF478)) {
                errorUtility.addTranslationError(String.format("CDD02 data element code (%s) is invalid", cdd02),
                    cddSegmentString, "CDD02",
                    cddSegment.getCurrentSegmentBuffer("^", ">"));
            }

            if (!StringUtil.isBlankOrNull(cdd05)
                && !x12CodeTableManager.isCodeValid(
                cdd05, f1073Record.minLength, f1073Record.maxLength, X12CodeTableSet1.codeTableF1073)) {
                errorUtility.addTranslationError(String.format("CDD05 data element code (%s) is invalid", cdd05),
                    cddSegmentString, "CDD05",
                    cddSegment.getCurrentSegmentBuffer("^", ">"));
            }

            if (!StringUtil.isBlankOrNull(cdd08)
                && !x12CodeTableManager.isCodeValid(
                cdd08, f355Record.minLength, f355Record.maxLength, X12CodeTableSet2.codeTableF355)) {
                errorUtility.addTranslationError(String.format("CDD08 data element code (%s) is invalid", cdd08),
                    cddSegmentString, "CDD08",
                    cddSegment.getCurrentSegmentBuffer("^", ">"));
            }

            validateCdd10DataElement(cddSegment, errorUtility, cddSegmentString);
        }
    }

    private void validateCdd10DataElement(X12Segment cddSegment,
                                          TranslationErrorUtility errorUtility, String cddSegmentString) {
        final String cdd10String = "CDD10";
        final String cdd10 = cddSegment.lookupElement(cdd10String);

        if (!StringUtil.isBlankOrNull(cdd10)
            && !x12CodeTableManager.isCodeValid(
            cdd10, f236Record.minLength, f236Record.maxLength, X12CodeTableSet2.codeTableF236)) {
            errorUtility.addTranslationError(String.format(TRANSLATION_ERROR_INVALID, cdd10String, cdd10),
                cddSegmentString, cdd10String,
                cddSegment.getCurrentSegmentBuffer("^", ">"));
        }
    }

    public void validatePtdSegment(X12Segment ptdSegment, TranslationErrorUtility errorUtility) {
        final String ptd01String = "PTD01";
        final String ptd01 = ptdSegment.lookupElement(ptd01String);

        if (!ptdSegment.getElements().isEmpty() && !StringUtil.isBlankOrNull(ptd01) && !x12CodeTableManager.isCodeValid(
                ptd01, f521Record.minLength, f521Record.maxLength, X12CodeTableSet2.codeTableF521)) {
            errorUtility.addTranslationError(String.format(TRANSLATION_ERROR_INVALID, ptd01String, ptd01),
                    "PTD segment", ptd01String,
                    ptdSegment.getCurrentSegmentBuffer("^", ">"));
        }
    }

    public void validateQtySegment(X12Segment qtySegment, TranslationErrorUtility errorUtility) {
        final String qty01String = "QTY01";
        final String qty01 = qtySegment.lookupElement(qty01String);

        if (!qtySegment.getElements().isEmpty() && !StringUtil.isBlankOrNull(qty01) && !x12CodeTableManager.isCodeValid(
            qty01, f673Record.minLength, f673Record.maxLength, X12CodeTableSet2.codeTableF673)) {
            errorUtility.addTranslationError(String.format(TRANSLATION_ERROR_INVALID, qty01String, qty01),
                "QTY segment", qty01String,
                qtySegment.getCurrentSegmentBuffer("^", ">"));
        }
    }

    public void validateBmgSegment(X12Segment bmgSegment, TranslationErrorUtility errorUtility) {
        final String bmg01String = "BMG01";
        final String bmg01 = bmgSegment.lookupElement(bmg01String);

        if (!bmgSegment.getElements().isEmpty() && !x12CodeTableManager.isCodeValid(
            bmg01, f353Record.minLength, f353Record.maxLength, X12CodeTableSet2.codeTableF353)) {
            errorUtility.addTranslationError(String.format(TRANSLATION_ERROR_INVALID,bmg01String, bmg01),
                bmg01, bmg01String,
                bmgSegment.getCurrentSegmentBuffer("^", ">"));
        }
    }

    public void validateBsiSegment(X12Segment bsiSegment, TranslationErrorUtility errorUtility) {
        final String bsi01String = "BSI01";
        final String bsi01 = bsiSegment.lookupElement(bsi01String);
        final String bsi03String = "BSI03";
        final String bsi03 = bsiSegment.lookupElement(bsi03String);
        final String bsi07String = "BSI07";
        final String bsi07 = bsiSegment.lookupElement(bsi07String);
        final String bsi08String = "BSI08";
        final String bsi08 = bsiSegment.lookupElement(bsi08String);

        if (!bsiSegment.getElements().isEmpty()) {
            if (!x12CodeTableManager.isCodeValid(
                bsi01, f1270Record.minLength, f1270Record.maxLength, X12CodeTableSet2.codeTableF1270)) {
                errorUtility.addTranslationError(String.format(TRANSLATION_ERROR_INVALID, bsi01String, bsi01),
                    bsi01, bsi01String,
                    bsiSegment.getCurrentSegmentBuffer("^", ">"));
            }

            if (!x12CodeTableManager.isCodeValid(
                bsi03, f847Record.minLength, f847Record.maxLength, X12CodeTableSet1.codeTableF847)) {
                errorUtility.addTranslationError(String.format(TRANSLATION_ERROR_INVALID, bsi03String, bsi03),
                    bsi03, bsi03String,
                    bsiSegment.getCurrentSegmentBuffer("^", ">"));
            }

            if (!x12CodeTableManager.isCodeValid(
                bsi07, f353Record.minLength, f353Record.maxLength, X12CodeTableSet2.codeTableF353)) {
                errorUtility.addTranslationError(String.format(TRANSLATION_ERROR_INVALID, bsi07String, bsi07),
                    bsi07, bsi07String,
                    bsiSegment.getCurrentSegmentBuffer("^", ">"));
            }

            if (!x12CodeTableManager.isCodeValid(
                bsi08, f640Record.minLength, f640Record.maxLength, X12CodeTableSet1.codeTableF640)) {
                errorUtility.addTranslationError(String.format(TRANSLATION_ERROR_INVALID, bsi08String, bsi08),
                    bsi08, bsi08String,
                    bsiSegment.getCurrentSegmentBuffer("^", ">"));
            }
        }
    }

    public void validateHlSegment(X12Segment hlSegment, TranslationErrorUtility errorUtility) {
        final String hl03String = "HL03";
        final String hl03 = hlSegment.lookupElement(hl03String);

        if (!hlSegment.getElements().isEmpty() && !x12CodeTableManager.isCodeValid(
            hl03, f735Record.minLength, f735Record.maxLength, X12CodeTableSet1.codeTableF735)) {
            errorUtility.addTranslationError(String.format(TRANSLATION_ERROR_INVALID, hl03String, hl03),
                hl03, hl03String,
                hlSegment.getCurrentSegmentBuffer("^", ">"));
        }
    }

    public void validateBsnSegment(X12Segment bsnSegment, TranslationErrorUtility errorUtility) {
        final String bsn01String = "BSN01";
        final String bsn06String = "BSN06";
        final String bsn01 = bsnSegment.lookupElement(bsn01String);
        final String bsn06 = bsnSegment.lookupElement(bsn06String);

        if (!bsnSegment.getElements().isEmpty()) {
            if (!x12CodeTableManager.isCodeValid(
                bsn01, f353Record.minLength, f353Record.maxLength, X12CodeTableSet2.codeTableF353)) {
                errorUtility.addTranslationError(String.format(TRANSLATION_ERROR_INVALID, bsn01String, bsn01),
                    bsn01, bsn01String,
                    bsnSegment.getCurrentSegmentBuffer("^", ">"));
            }

            if (!x12CodeTableManager.isCodeValid(
                bsn06, f640Record.minLength, f640Record.maxLength, X12CodeTableSet1.codeTableF640)) {
                errorUtility.addTranslationError(String.format(TRANSLATION_ERROR_INVALID, bsn06String, bsn06),
                    bsn06, bsn06String,
                    bsnSegment.getCurrentSegmentBuffer("^", ">"));
            }
        }
    }

    public void validateTd5Segment(X12Segment td5Segment, TranslationErrorUtility errorUtility) {
        final String td504String = "TD504";
        final String td504 = td5Segment.lookupElement(td504String);

        if (!td5Segment.getElements().isEmpty() && !x12CodeTableManager.isCodeValid(
            td504, f91Record.minLength, f91Record.maxLength, X12CodeTableSet1.codeTableF91)) {
            errorUtility.addTranslationError(String.format(TRANSLATION_ERROR_INVALID, td504String, td504),
                td504, td504String,
                td5Segment.getCurrentSegmentBuffer("^", ">"));
        }
    }

    public void validateAckSegment(X12Segment ackSegment, TranslationErrorUtility errorUtility) {
        final String ack01String = "ACK01";
        final String ack01 = ackSegment.lookupElement(ack01String);

        if (!ackSegment.getElements().isEmpty() && !x12CodeTableManager.isCodeValid(
            ack01, f668Record.minLength, f668Record.maxLength, X12CodeTableSet1.codeTableF668)) {
            errorUtility.addTranslationError(String.format(TRANSLATION_ERROR_INVALID, ack01String, ack01),
                ack01, ack01String,
                ackSegment.getCurrentSegmentBuffer("^", ">"));
        }
    }

    public void validateSn1Segment(X12Segment sn1Segment, TranslationErrorUtility errorUtility) {
        final String sn1SegmentString = "SN1 segment";
        final String sn103String = "SN103";
        final String sn103 = sn1Segment.lookupElement(sn103String);

        if (!sn1Segment.getElements().isEmpty()) {
            if (StringUtil.isBlankOrNull(sn103)) {
                errorUtility.addTranslationError("SN103 data element is missing",
                    sn1SegmentString, sn103String,
                    sn1Segment.getCurrentSegmentBuffer("^", ">"));
            } else {
                if (!x12CodeTableManager.isCodeValid(
                    sn103, f355Record.minLength, f355Record.maxLength, X12CodeTableSet2.codeTableF355)) {
                    errorUtility.addTranslationError(
                        String.format(TRANSLATION_ERROR_INVALID, sn103String, sn103),
                        sn1SegmentString, sn103String,
                        sn1Segment.getCurrentSegmentBuffer("^", ">"));
                }
            }
        }
    }

    public void validateAk1Segment(X12Segment ak1Segment, TranslationErrorUtility errorUtility) {
        final String ak101String = "AK101";
        final String ak101 = ak1Segment.lookupElement(ak101String);

        if (!ak1Segment.getElements().isEmpty() && !x12CodeTableManager.isCodeValid(
            ak101, f479Record.minLength, f479Record.maxLength, X12CodeTableSet2.codeTableF479)) {
            errorUtility.addTranslationError(String.format(TRANSLATION_ERROR_INVALID, ak101String, ak101),
                ak101, ak101String,
                ak1Segment.getCurrentSegmentBuffer("^", ">"));
        }
    }

    public void validateAk2Segment(X12Segment ak2Segment, TranslationErrorUtility errorUtility) {
        final String ak201String = "AK201";
        final String ak201 = ak2Segment.lookupElement(ak201String);

        if (!ak2Segment.getElements().isEmpty() && !x12CodeTableManager.isCodeValid(
            ak201, f143Record.minLength, f143Record.maxLength, X12CodeTableSet1.codeTableF143)) {
            errorUtility.addTranslationError(String.format(TRANSLATION_ERROR_INVALID, ak201String, ak201),
                ak201, ak201String,
                ak2Segment.getCurrentSegmentBuffer("^", ">"));
        }
    }

    public void validateAk5Segment(X12Segment ak5Segment, TranslationErrorUtility errorUtility) {
        final String ak501String = "AK501";
        final String ak501 = ak5Segment.lookupElement(ak501String);

        if (!ak5Segment.getElements().isEmpty() && !x12CodeTableManager.isCodeValid(
            ak501, f717Record.minLength, f717Record.maxLength, X12CodeTableSet1.codeTableF717)) {
            errorUtility.addTranslationError(String.format(TRANSLATION_ERROR_INVALID, ak501String, ak501),
                ak501, ak501String,
                ak5Segment.getCurrentSegmentBuffer("^", ">"));
        }
    }

    public void validateAk9Segment(X12Segment ak9Segment, TranslationErrorUtility errorUtility) {
        final String ak901String = "AK901";
        final String ak901 = ak9Segment.lookupElement(ak901String);

        if (!ak9Segment.getElements().isEmpty() && !x12CodeTableManager.isCodeValid(
            ak901, f715Record.minLength, f715Record.maxLength, X12CodeTableSet1.codeTableF715)) {
            errorUtility.addTranslationError(String.format(TRANSLATION_ERROR_INVALID, ak901String, ak901),
                ak901, ak901String,
                ak9Segment.getCurrentSegmentBuffer("^", ">"));
        }
    }

    public void validateG66Segment(X12Segment g66Segment, TranslationErrorUtility errorUtility) {
        final String g6602String = "G6602";
        final String g6602 = g66Segment.lookupElement(g6602String);

        if (!g66Segment.getElements().isEmpty() && !x12CodeTableManager.isCodeValid(
            g6602, f91Record.minLength, f91Record.maxLength, X12CodeTableSet1.codeTableF91)) {
            errorUtility.addTranslationError(String.format(TRANSLATION_ERROR_INVALID, g6602String, g6602),
                g6602, g6602String,
                g66Segment.getCurrentSegmentBuffer("^", ">"));
        }
    }

    public void validateW06Segment(X12Segment w06Segment, TranslationErrorUtility errorUtility) {
        final String w0611String = "W0611";
        final String bsn11 = w06Segment.lookupElement(w0611String);

        if (!w06Segment.getElements().isEmpty() && !x12CodeTableManager.isCodeValid(
            bsn11, f640Record.minLength, f640Record.maxLength, X12CodeTableSet1.codeTableF640)) {

            errorUtility.addTranslationError(String.format(TRANSLATION_ERROR_INVALID, w0611String, bsn11),
                bsn11, w0611String,
                w06Segment.getCurrentSegmentBuffer("^", ">"));

        }
    }

    public void validateDdSegment(X12Segment ddSegment, TranslationErrorUtility errorUtility) {
        final String dd01String = "DD01";
        final String dd02String = "DD02";
        final String dd01 = ddSegment.lookupElement(dd01String);
        final String dd02 = ddSegment.lookupElement(dd02String);

        if (!ddSegment.getElements().isEmpty()) {
            if (StringUtil.isBlankOrNull(dd01)) {
                errorUtility.addTranslationError("DD01 data element is missing",
                    "DD segment", dd01String,
                    ddSegment.getCurrentSegmentBuffer("^", ">"));
            }

            if (!x12CodeTableManager.isCodeValid(
                dd02, f1270Record.minLength, f1270Record.maxLength, X12CodeTableSet2.codeTableF1270)) {
                errorUtility.addTranslationError(String.format(TRANSLATION_ERROR_INVALID, dd02String, dd02),
                    "DD segment", dd02String,
                    ddSegment.getCurrentSegmentBuffer("^", ">"));
            }
        }
    }

    public void validateOtiSegment(X12Segment otiSegment, TranslationErrorUtility errorUtility) {
        final String otiSegmentString = "OTI segment";
        final String oti01String = "OTI01";
        final String oti02String = "OTI02";
        final String oti03String = "OTI03";
        final String oti01 = otiSegment.lookupElement(oti01String);
        final String oti02 = otiSegment.lookupElement(oti02String);
        final String oti03 = otiSegment.lookupElement(oti03String);

        if (StringUtil.isBlankOrNull(oti01)) {
            errorUtility.addTranslationError(String.format(MISSING_DATA_ELEMENT_MESSAGE, oti01String),
                otiSegmentString, oti01String,
                otiSegment.getCurrentSegmentBuffer("^", ">"));
        }

        if (StringUtil.isBlankOrNull(oti02)) {
            errorUtility.addTranslationError(String.format(MISSING_DATA_ELEMENT_MESSAGE, oti02String),
                otiSegmentString, oti02String,
                otiSegment.getCurrentSegmentBuffer("^", ">"));
        }

        if (StringUtil.isBlankOrNull(oti03)) {
            errorUtility.addTranslationError(String.format(MISSING_DATA_ELEMENT_MESSAGE, oti03String),
                otiSegmentString, oti03String,
                otiSegment.getCurrentSegmentBuffer("^", ">"));
        }
    }
}
