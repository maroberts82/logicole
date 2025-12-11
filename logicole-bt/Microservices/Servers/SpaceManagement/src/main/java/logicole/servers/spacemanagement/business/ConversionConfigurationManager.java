package logicole.servers.spacemanagement.business;

import logicole.common.datamodels.general.Configuration;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.spacemanagement.business.conversion.models.DxfToSvgConversionConfiguration;
import logicole.servers.spacemanagement.dao.ConfigurationDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.Hashtable;
import java.util.List;

@ApplicationScoped
public class ConversionConfigurationManager extends BaseManager{

    @Inject
    private ConfigurationDao configurationDao;

    private Hashtable<String, String> converterProperties = new Hashtable<>();

    public DxfToSvgConversionConfiguration loadConversionConfiguration() {
        DxfToSvgConversionConfiguration config = new DxfToSvgConversionConfiguration();

        loadDictionary();
        config.roomNumberLayerNamesList = getConfigPropertyListOrDefault("converter.roomNumberLayerNamesList", "G-ANNO-KEYN;A-USER-2");
        config.roomNameLayerNamesList = getConfigPropertyListOrDefault("converter.roomNameLayerNamesList","G-ANNO-TEXT");
        config.structuralLayersList = getConfigPropertyListOrDefault("converter.structuralLayersList", "S-COLS;A-WALL-INTR;A-COLS-ENCL");
        config.polyLineAreaLayerName = getConfigPropertyOrDefault("converter.polyLineAreaLayerName","A-AREA-LINE");
        config.svgBackgroundColor = getConfigPropertyOrDefault("converter.svgBackgroundColor", "rgb(53, 54, 58)");
        config.dxfSourceFileAttributeName = getConfigPropertyOrDefault("converter.dxfSourceFileAttributeName", "data-logicole-dxf-source-file");
        config.conversionDateAttributeName = getConfigPropertyOrDefault("converter.conversionDateAttributeName", "data-logicole-conversion-date");
        config.drawingUnitTypeAttributeName = getConfigPropertyOrDefault("converter.drawingUnitTypeAttributeName", "data-logicole-dxf-drawing-unit-type");
        config.drawingUnitAttributeName = getConfigPropertyOrDefault("converter.drawingUnitAttributeName", "data-logicole-dxf-drawing-unit");
        config.linearFormatAttributeName = getConfigPropertyOrDefault("converter.linearFormatAttributeName", "data-logicole-dxf-linear-format");
        config.linearPrecisionAttributeName = getConfigPropertyOrDefault("converter.linearPrecisionAttributeName", "data-logicole-dxf-linear-precision");
        config.perimeterUnitAttributeName = getConfigPropertyOrDefault("converter.perimeterUnitAttributeName", "data-logicole-perimeter-unit");
        config.areaUnitAttributeName = getConfigPropertyOrDefault("converter.areaUnitAttributeName", "data-logicole-area-unit");
        config.logicoleAreaAttributeName = getConfigPropertyOrDefault("converter.logicoleAreaAttributeName", "data-logicole-area");
        config.logicolePerimeterAttributeName = getConfigPropertyOrDefault("converter.logicolePerimeterAttributeName", "data-logicole-perimeter");
        config.dxfAreaAttributeName = getConfigPropertyOrDefault("converter.dxfAreaAttributeName", "data-logicole-dxf-area");
        config.dxfPerimeterAttributeName = getConfigPropertyOrDefault("converter.dxfPerimeterAttributeName", "data-logicole-dxf-perimeter");
        config.formattedAreaAttributeName = getConfigPropertyOrDefault("converter.formattedAreaAttributeName", "data-logicole-fmt-area");
        config.formattedPerimeterAttributeName = getConfigPropertyOrDefault("converter.formattedPerimeterAttributeName", "data-logicole-fmt-perimeter");
        config.roomNumberAttributeName = getConfigPropertyOrDefault("converter.roomNumberAttributeName", "data-logicole-room-number");
        config.roomNameAttributeName = getConfigPropertyOrDefault("converter.roomNameAttributeName", "data-logicole-room-name");
        config.defaultImperialPerimeterUnitValue = getConfigPropertyOrDefault("converter.defaultImperialPerimeterUnitValue", "FT");
        config.defaultMetricPerimeterUnitValue = getConfigPropertyOrDefault("converter.defaultMetricPerimeterUnitValue", "ME");
        config.defaultImperialAreaUnitValue = getConfigPropertyOrDefault("converter.defaultImperialAreaUnitValue", "SF");
        config.defaultMetricAreaUnitValue = getConfigPropertyOrDefault("converter.defaultMetricAreaUnitValue", "SM");
        config.defaultImperialLineWidth = getConfigPropertyOrDefault("converter.defaultImperialLineWidth", "1");

        return config;
    }

    protected void loadDictionary() {
        List<Configuration> configList = configurationDao.getConfigPropertyStartsWith("converter.");
        converterProperties = new Hashtable<>();
        for (Configuration cfg : configList) {
            converterProperties.put(cfg.property, cfg.value);
        }
    }

    protected List<String> getConfigPropertyListOrDefault(String propertyName, String defaultValue) {
        String value = getConfigPropertyOrDefault(propertyName, defaultValue);
        return convertDelimitedStringToList(value);
    }

    protected String getConfigPropertyOrDefault(String propertyName, String defaultValue) {
        String val = null;
        if (converterProperties.containsKey(propertyName)) {
            val = converterProperties.get(propertyName);
        }
        if (StringUtil.isBlankOrNull(val)) {
            val = defaultValue;
        }
        return val;
    }

    protected List<String> convertDelimitedStringToList(String value) {
        String[] parts = value.split("[,;:]");
        List<String> list = new ArrayList<>();
        for (String part : parts) {
            list.add(part);
        }
        return list;
    }
}
