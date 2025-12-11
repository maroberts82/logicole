package logicole.servers.spacemanagement.business.conversion.converters;

import logicole.servers.spacemanagement.business.conversion.converters.text.TextAttributes;
import logicole.servers.spacemanagement.business.conversion.converters.text.TextConversionUtility;
import logicole.servers.spacemanagement.business.conversion.models.DxfDocument;
import logicole.servers.spacemanagement.business.conversion.models.DxfVertex;
import logicole.servers.spacemanagement.business.conversion.models.GroupEntities;
import logicole.servers.spacemanagement.business.conversion.models.entities.DxfEntity;
import logicole.servers.spacemanagement.business.conversion.models.entities.DxfText;
import logicole.servers.spacemanagement.business.conversion.models.objects.DxfGroupObject;
import logicole.servers.spacemanagement.business.conversion.models.objects.DxfObject;

import java.awt.*;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Map.Entry;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class DxfToSvgUtility {

    private DxfToSvgUtility() { }

    public static String formatDouble(Double value) {
        return formatDouble(value, 6);
    }

    public static String formatDouble(Double value, int decimalPlaces) {
        String retVal = String.format(buildDecimalFormat(decimalPlaces), value);
        String decimalPattern = new String(new char[decimalPlaces]).replace('\0', '0');
        if (retVal.endsWith("." + decimalPattern)) {
            retVal = retVal.substring(0, retVal.length() - decimalPattern.length() - 1);
        }
        return retVal;
    }

    public static String replaceSpacesWithUnicodeSpace(String textValue) {
        textValue = textValue.replace(" ", convertUnicodeToString(TextConversionUtility.PUNCTUATION_SPACE_CHARACTER));
        return textValue;
    }

    public static String convertUnicodeToString(int unicodeValue) {
        return new String(Character.toChars(unicodeValue));
    }

    public static String removeNonLatinCharacters(String str, String replacementStr) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < str.length(); i++) {
            char ch = str.charAt(i);
            Character.UnicodeBlock block = Character.UnicodeBlock.of(ch);
            if (block == Character.UnicodeBlock.BASIC_LATIN) {
                sb.append(ch);
            } else {
                sb.append(replacementStr);
            }
        }
        return sb.toString();
    }

    private static String buildDecimalFormat(int decimalPlaces) {
        return "%." + decimalPlaces + "f";
    }

    public static String getDictionaryKeyForName(String name) {
        if (name == null) {
            return "ID_NULL";
        }
        StringBuilder sb = new StringBuilder();
        for (char c : name.toCharArray()) {
            if (Character.isLetterOrDigit(c)) {
                sb.append(c);
            } else if ((c == '_') || (c == '-') || (c == '.')) {
                sb.append(c);
            } else {
                sb.append("_#");
                sb.append((int) c);
                sb.append("_");
            }
        }
        if ((!Character.isLetter(name.toCharArray()[0])) && (!name.startsWith("_"))) {
            sb.insert(0, "ID_");
        }
        String id = sb.toString();
        if ((id.startsWith("_") && (!name.startsWith("_")))) {
            id = "ID" + id;
        }
        id = id.replace("__", "_");
        return id;
    }

    public static String getDxfValueForDictionaryKey(String dictionaryKey) {
        String dxfString;
        if (dictionaryKey.equalsIgnoreCase("ID_NULL")) {
            return null;
        }
        dxfString = dictionaryKey;
        if (dxfString.startsWith("ID_")) {
            dxfString = dxfString.substring(3);
        }
        Pattern pattern = Pattern.compile("#[0-9]+_");
        Matcher matcher = pattern.matcher(dxfString);
        Map<String, Character> replacements = new HashMap<>();
        while (matcher.find()) {
            String part = matcher.group();
            if (!replacements.containsKey(part)) {
                String numPart = part.substring(1, part.length() - 1);
                char ch = (char) Integer.parseInt(numPart);
                replacements.put(part, ch);
            }
        }
        for (Entry<String, Character> entry : replacements.entrySet()) {
            String find = entry.getKey();
            String repl = (entry.getValue()).toString();
            dxfString = dxfString.replace(find, repl);
        }
        dxfString = dxfString.replace("_", "");
        return dxfString;
    }

    protected static DxfEntity findEntity(String entityHandle, List<DxfEntity> entities) {
        DxfEntity foundEntity = null;
        for (DxfEntity ent : entities) {
            if ((ent.handle != null) && (ent.handle.equalsIgnoreCase(entityHandle))) {
                foundEntity = ent;
                break;
            }
        }
        return foundEntity;
    }

    public static Graphics getGraphics() {
        Image image = new BufferedImage(1024, 1024, BufferedImage.TYPE_INT_ARGB);
        return image.getGraphics();
    }

    public static Rectangle2D.Double getTextStringBoundingBox(String textVal, double fontSizeVal) {
        return getTextStringBoundingBox(getGraphics(), textVal, fontSizeVal);
    }

    public static Rectangle2D.Double getTextStringBoundingBox(Graphics g, String textVal, double fontSizeVal) {
        int iFontSize = (int)Math.ceil(fontSizeVal);
        if (fontSizeVal < 8) {
            iFontSize = (int) Math.ceil(fontSizeVal * 1000);
        }
        Font f = new Font(ConversionUtility.DEFAULT_FONT, Font.PLAIN, iFontSize);
        FontMetrics fm = g.getFontMetrics(f);
        textVal = DxfToSvgUtility.removeNonLatinCharacters(textVal, " ");
        Rectangle2D size = fm.getStringBounds(textVal, g);

        double width = size.getWidth();
        double height = size.getHeight();
        if (fontSizeVal < 8) {
            width /= 1000.0;
            height /= 1000.0;
        }
        Rectangle2D.Double r = new Rectangle2D.Double(0, 0, width, height);
        g.dispose();
        return r;
    }

    public static Rectangle2D.Double setOriginForBoundingBox(Rectangle2D.Double bbox, 
        DxfText textEntity, TextAttributes textAttributes) {
        DxfVertex alignmentPoint;

        if ((textAttributes.getHorizontalJustification() == TextAttributes.HORIZ_ALIGN_LEFT) && 
            (textAttributes.getVerticalJustification() == TextAttributes.VERT_ALIGN_BASELINE)) {
            alignmentPoint = textEntity.firstAlignmentPoint;
        } else {
            alignmentPoint = textEntity.secondAlignmentPoint;
        }
        bbox.x = alignmentPoint.getX();
        bbox.y = alignmentPoint.getY();
        if (textAttributes.getHorizontalJustification() == TextAttributes.HORIZ_ALIGN_CENTER) {
            bbox.x -= (bbox.width / 2);
        }
        // TODO: FUTURE - handle right justification and vertical alignment codes
        return bbox;

    }

    public static Arc2D.Double createArcFromBulge(DxfVertex startPoint, DxfVertex endPoint, double bulge) {
        double alpha = Math.atan(bulge) * 4.0;

        DxfVertex middle = new DxfVertex();
        middle.setX((startPoint.getX() + endPoint.getX()) / 2.0);
        middle.setY((startPoint.getY() + endPoint.getY()) / 2.0);
        middle.setZ(0.0);

        double dist = GeometryUtility.getDistanceBetweenPoints(startPoint, endPoint) / 2.0;

        double radius = Math.abs(dist / Math.sin(alpha / 2.0));

        double wu = Math.abs(Math.pow(radius, 2.0) - Math.pow(dist, 2.0));
        double hypotenuse = Math.sqrt(wu);

        double angle = GeometryUtility.getAngleBetweenPoints(startPoint, endPoint);

        if (bulge > 0.0) {
            angle += GeometryUtility.M_PI_2;
        } else {
            angle -= GeometryUtility.M_PI_2;
        }

        if (Math.abs(alpha) > GeometryUtility.M_PI) {
            hypotenuse *= -1.0;
        }

        DxfVertex center = GeometryUtility.getPolarCoordinates(hypotenuse, angle);
        center = GeometryUtility.addPoints(center, middle);

        double angle1 = GeometryUtility.getAngleBetweenPoints(center, startPoint);
        double angle2 = GeometryUtility.getAngleBetweenPoints(center, endPoint);

        return new Arc2D.Double(startPoint.getX(), startPoint.getY(),
                endPoint.getX() - startPoint.getX(), endPoint.getY() - startPoint.getY(), angle1, angle2, Arc2D.OPEN);
    }

    public static Ellipse2D.Double createEllipse(double centerX, double centerY, double radiusX, double radiusY) {
        double upperLeftX = centerX - radiusX;
        double upperLeftY = centerY - radiusY;
        double width = radiusX * 2;
        double height = radiusY * 2;
        return new Ellipse2D.Double(upperLeftX, upperLeftY, width, height);
    }

}
