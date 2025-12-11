package logicole.servers.spacemanagement.business.conversion.converters.text;

import logicole.servers.spacemanagement.business.conversion.converters.DxfToSvgUtility;
import logicole.servers.spacemanagement.business.conversion.models.entities.DxfAttDef;
import logicole.servers.spacemanagement.business.conversion.models.entities.DxfEntity;
import logicole.servers.spacemanagement.business.conversion.models.entities.DxfText;
import org.w3c.dom.Element;

import java.awt.geom.Rectangle2D;

public class TextConversionUtility {

    public static final int EMPTY_CHARACTER = 8709;
    public static final int DEGREE_CHARACTER = 176;
    public static final int OVERLINE_CHARACTER = 8254;
    public static final int PLUS_MINUS_CHARACTER = 177;
    public static final int CENTERLINE_CHARACTER = 8452;
    public static final int PROPERTYLINE_CHARACTER = 8522;
    public static final int COPYRIGHT_CHARACTER = 169;
    public static final int TRIANGLE_CHARACTER = 916;
    public static final int ANGLE_CHARACTER = 8736;
    public static final int SUBSCRIPT_2_CHARACTER = 178;
    public static final int FLOOD_LINE_CHARACTER = 8776;
    public static final int GREATER_THAN_OR_EQUAL_CHARACTER = 8805;
    public static final int LESS_THAN_OR_EQUAL_CHARACTER = 8804;
    public static final int PUNCTUATION_SPACE_CHARACTER = 8200;

    private TextConversionUtility() {

    }

    public static TextAttributes getTextAttributes(DxfEntity entity) {
        TextAttributes ta = new TextAttributes();
        if (entity instanceof DxfText) {
            DxfText text = (DxfText) entity;
            ta.setHasValidText(true);
            if ((text.horizontalJustification == 0) && (text.verticalJustification == 0)) {
                ta.setX(text.firstAlignmentPoint.getX());
                ta.setY(text.firstAlignmentPoint.getY());
            } else {
                ta.setX(text.secondAlignmentPoint.getX());
                ta.setY(text.secondAlignmentPoint.getY());
            }
            ta.setHorizontalJustification(text.horizontalJustification);
            ta.setVerticalJustification(text.verticalJustification);
            ta.setFontSize(text.textHeight);
            ta.setAngle(text.textRotation);
            ta.getFirstAlignmentPoint().x = text.firstAlignmentPoint.getX();
            ta.getFirstAlignmentPoint().y = text.firstAlignmentPoint.getY();
            ta.getSecondAlignmentPoint().x = text.secondAlignmentPoint.getX();
            ta.getSecondAlignmentPoint().y = text.secondAlignmentPoint.getY();
            ta.setId(text.handle);
        } else if (entity instanceof DxfAttDef) {
            DxfAttDef attDef = (DxfAttDef) entity;
            ta.setHasValidText(true);
            if ((attDef.horizontalTextJustificationType == 0) && (attDef.verticalTextJustificationType == 0)) {
                ta.setX(attDef.firstAlignmentPoint.getX());
                ta.setY(attDef.firstAlignmentPoint.getY());
            } else {
                ta.setX(attDef.secondAlignmentPoint.getX());
                ta.setY(attDef.secondAlignmentPoint.getY());
            }
            ta.setHorizontalJustification(attDef.horizontalTextJustificationType);
            ta.setVerticalJustification(attDef.verticalTextJustificationType);
            ta.setFontSize(attDef.textHeight);
            ta.setAngle(attDef.textRotation);
            ta.setPromptStr(attDef.promptString);
            ta.getFirstAlignmentPoint().x = attDef.firstAlignmentPoint.getX();
            ta.getFirstAlignmentPoint().y = attDef.firstAlignmentPoint.getY();
            ta.getSecondAlignmentPoint().x = attDef.secondAlignmentPoint.getX();
            ta.getSecondAlignmentPoint().y = attDef.secondAlignmentPoint.getY();
            ta.setId(attDef.handle);
        }
        return ta;
    }

    public static String getTransformString(TextAttributes ta) {
        StringBuilder sb = new StringBuilder();
        sb.append("matrix(1 0 0 -1 0 ");
        sb.append(DxfToSvgUtility.formatDouble(ta.getY() * 2));
        sb.append(") ");
        if (ta.getAngle() != 0) {
            sb.append("rotate (");
            sb.append(DxfToSvgUtility.formatDouble(-ta.getAngle()));
            sb.append(" ");
            sb.append(DxfToSvgUtility.formatDouble(ta.getX()));
            sb.append(" ");
            sb.append(DxfToSvgUtility.formatDouble(ta.getY()));
            sb.append(")");
        } else if (ta.getSecondAlignmentPoint().y == 1) {
            sb.append("rotate (-90 ");
            sb.append(DxfToSvgUtility.formatDouble(ta.getX()));
            sb.append(" ");
            sb.append(DxfToSvgUtility.formatDouble(ta.getY()));
            sb.append(")");
        } else if (ta.getSecondAlignmentPoint().y == -1) {
            sb.append("rotate (90 ");
            sb.append(DxfToSvgUtility.formatDouble(ta.getX()));
            sb.append(" ");
            sb.append(DxfToSvgUtility.formatDouble(ta.getY()));
            sb.append(")");
        }
        return sb.toString().trim();
    }

    public static void addTextSpans(Element textElement, TextAttributes ta, String textStr) {
        Rectangle2D.Double bbox = DxfToSvgUtility.getTextStringBoundingBox(" ", ta.getFontSize());
        double spaceWidth = bbox.width;
        double lineHeight = bbox.height;

        double currentX = ta.getX();
        double currentY = ta.getY();

        String[] lines = textStr.split("\r\n");
        for (String line : lines) {
            boolean isUnderlined = line.toUpperCase().startsWith("%%U");
            if (isUnderlined) {
                line = line.substring(3);
            }
            if (isTextAnchorMiddle(ta.getHorizontalJustification())) {
                Rectangle2D.Double lineBbox = DxfToSvgUtility.getTextStringBoundingBox(line, ta.getFontSize());
                currentX -= (lineBbox.width / 2);
            }
            String[] words = line.split(" ");
            for (String word : words) {
                bbox = DxfToSvgUtility.getTextStringBoundingBox(word, ta.getFontSize());
                Element tspan = textElement.getOwnerDocument().createElement("tspan");
                tspan.setAttribute("x", DxfToSvgUtility.formatDouble(currentX));
                tspan.setAttribute("y", DxfToSvgUtility.formatDouble(currentY));
                if (isUnderlined) {
                    tspan.setAttribute("text-decoration", "underline");
                }
                if (ta.getVerticalJustification() == 2) {
                    tspan.setAttribute("dominant-baseline", "middle");
                }
                word = processSpecialCharacterEscapes(word);
                word = DxfToSvgUtility.replaceSpacesWithUnicodeSpace(word);
                tspan.setTextContent(word);
                textElement.appendChild(tspan);
                currentX += bbox.width + spaceWidth;
            }
            currentX = ta.getX();
            currentY += lineHeight;
        }
    }

    protected static String processSpecialCharacterEscapes(String textValue) {
        textValue = textValue
                .replace("%%C", DxfToSvgUtility.convertUnicodeToString(EMPTY_CHARACTER))
                .replace("%%129", DxfToSvgUtility.convertUnicodeToString(EMPTY_CHARACTER))
                .replace("%%174", DxfToSvgUtility.convertUnicodeToString(EMPTY_CHARACTER))
                .replace("%%D", DxfToSvgUtility.convertUnicodeToString(DEGREE_CHARACTER))
                .replace("%%127", DxfToSvgUtility.convertUnicodeToString(DEGREE_CHARACTER))
                .replace("%%160", DxfToSvgUtility.convertUnicodeToString(DEGREE_CHARACTER))
                .replace("%%O", DxfToSvgUtility.convertUnicodeToString(OVERLINE_CHARACTER))
                .replace("%%P", DxfToSvgUtility.convertUnicodeToString(PLUS_MINUS_CHARACTER))
                .replace("%%130", DxfToSvgUtility.convertUnicodeToString(CENTERLINE_CHARACTER))
                .replace("%%131", DxfToSvgUtility.convertUnicodeToString(PROPERTYLINE_CHARACTER))
                .replace("%%128", DxfToSvgUtility.convertUnicodeToString(PLUS_MINUS_CHARACTER))
                .replace("%%153", DxfToSvgUtility.convertUnicodeToString(PLUS_MINUS_CHARACTER))
                .replace("%%147", DxfToSvgUtility.convertUnicodeToString(COPYRIGHT_CHARACTER))
                .replace("%%148", DxfToSvgUtility.convertUnicodeToString(TRIANGLE_CHARACTER))
                .replace("%%158", DxfToSvgUtility.convertUnicodeToString(ANGLE_CHARACTER))
                .replace("%%159", "ft" + DxfToSvgUtility.convertUnicodeToString(SUBSCRIPT_2_CHARACTER))
                .replace("%%161", DxfToSvgUtility.convertUnicodeToString(FLOOD_LINE_CHARACTER))
                .replace("%%162", DxfToSvgUtility.convertUnicodeToString(GREATER_THAN_OR_EQUAL_CHARACTER))
                .replace("%%166", DxfToSvgUtility.convertUnicodeToString(LESS_THAN_OR_EQUAL_CHARACTER));
        return textValue;
    }

    public static boolean isTextAnchorMiddle(int horizontalJustification) {
        // See page https://www.autodesk.com/techpubs/autocad/acad2000/dxf/index.htm?_ga=2.205001107.265248420.1594325932-1758546122.1570469833
        // Group Code 72
        //        Horizontal text justification type (optional, default = 0) integer codes (not bit-coded)
        //        0 = Left; 1= Center; 2 = Right
        //        3 = Aligned (if vertical alignment = 0)
        //        4 = Middle (if vertical alignment = 0)
        //        5 = Fit (if vertical alignment = 0)
        //        See the Group 72 and 73 integer codes table for clarification.
        boolean isMiddle = false;
        switch (horizontalJustification) {
            case 0: // text-anchor = 'start'
            case 2: // text-anchor = 'end'
                break;
            case 1:
            case 3:
            case 4:
            case 5:
            default:
                isMiddle = true;
                break;
        }
        return isMiddle;
    }
}
