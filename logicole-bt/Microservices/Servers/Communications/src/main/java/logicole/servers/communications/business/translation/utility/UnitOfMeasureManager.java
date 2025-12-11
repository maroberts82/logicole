package logicole.servers.communications.business.translation.utility;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import javax.enterprise.context.ApplicationScoped;

import logicole.common.datamodels.abi.PackageUnit;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;

@ApplicationScoped
public class UnitOfMeasureManager extends BaseManager {
    private List<PackageUnit> unitOfMeasureList;

    public UnitOfMeasureManager() {
        unitOfMeasureList = new ArrayList<>();
    }

    public boolean isEmpty() {
        return unitOfMeasureList.isEmpty();
    }

    public void create(List<PackageUnit> packageUnitList) {
        unitOfMeasureList.addAll(packageUnitList);
    }

    public String getAnsiUnitOfMeasureByDodUnitOfMeasure(String dodUOM) {
        String ansiUnitOfMeasure = dodUOM;

        for (PackageUnit pu : unitOfMeasureList) {
            if ((!StringUtil.isEmptyOrNull(pu.dodPackUnit)) &&
                (pu.dodPackUnit.equalsIgnoreCase(dodUOM))) {
                ansiUnitOfMeasure = pu.ansiPackUnit;
                break;
            }
        }

        return ansiUnitOfMeasure;
    }

    public String getDodUnitOfMeasureByAnsiUnitOfMeasure(String ansiUOM) {
        String dodUnitOfMeasure = ansiUOM;

        for (PackageUnit pu : unitOfMeasureList) {
            if ((!StringUtil.isEmptyOrNull(pu.dodPackUnit)) &&
                (pu.ansiPackUnit.equalsIgnoreCase(ansiUOM))) {
                    dodUnitOfMeasure = pu.dodPackUnit;
                break;
            }
        }

        return dodUnitOfMeasure;
    }

    public PackageUnit getDodPackageUnitByPackUnitTextAndAnsiCode(String text, String ansiCode) {
        PackageUnit dodPackageUnit = null;

        for (PackageUnit pu : unitOfMeasureList) {
            if ((!StringUtil.isEmptyOrNull(pu.packText))
                    && StringUtil.safeEqualsIgnoreCase(text, pu.packText)
                    && StringUtil.safeEqualsIgnoreCase(ansiCode, pu.ansiPackUnit)) {
                dodPackageUnit = pu;
                break;
            }
        }

        return dodPackageUnit;
    }

    public PackageUnit getAnsiPackageUnitByPackUnitTextAndDodCode(String text, String dodCode) {
        PackageUnit ansiPackageUnit = null;

        for (PackageUnit pu : unitOfMeasureList) {
            if ((!StringUtil.isEmptyOrNull(pu.packText))
                    && StringUtil.safeEqualsIgnoreCase(text, pu.packText)
                    && StringUtil.safeEqualsIgnoreCase(dodCode, pu.dodPackUnit)) {
                ansiPackageUnit = pu;
                break;
            }
        }

        return ansiPackageUnit;
    }

    public String getDodUnitOfMeasureForPackageTextAndAnsiCode(String text, String ansiPackageUnit) {
        String dodPU;
        PackageUnit pu = getDodPackageUnitByPackUnitTextAndAnsiCode(text, ansiPackageUnit);

        if (Objects.nonNull(pu)) {
            dodPU = pu.dodPackUnit;
        } else {
            dodPU = getDodUnitOfMeasureByAnsiUnitOfMeasure(ansiPackageUnit);
        }

        return dodPU;
    }

    public String getAnsiUnitOfMeasureForPackageTextAndDodCode(String text, String dodPackageUnit) {
        String ansiPU;
        PackageUnit pu = getAnsiPackageUnitByPackUnitTextAndDodCode(text, dodPackageUnit);

        if (Objects.nonNull(pu)) {
            ansiPU = pu.ansiPackUnit;
        } else {
            ansiPU = getAnsiUnitOfMeasureByDodUnitOfMeasure(dodPackageUnit);
        }

        return ansiPU;
    }
}





