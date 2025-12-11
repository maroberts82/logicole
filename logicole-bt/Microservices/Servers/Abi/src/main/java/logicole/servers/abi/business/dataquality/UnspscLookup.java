package logicole.servers.abi.business.dataquality;

import logicole.common.datamodels.abi.taxonomy.UnspscRecord;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.abi.dao.taxonomy.ABiTaxonomyDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class UnspscLookup extends BaseManager {
    private List<String> lookup;

    @Inject
    private ABiTaxonomyDao abiTaxonomyDao;

    private void buildLookupTable() {
        this.logger.info("Building UNSPSC Lookup Table.");
        lookup = new ArrayList<>();
        List<UnspscRecord> query = abiTaxonomyDao.getUnspscRecordQuery();
        query.forEach(record -> {
            String segment = record.segmentId;
            if (!StringUtil.isBlankOrNull(segment)) {
                lookup.add(segment);
            }

            String family = record.familyId;
            if (!StringUtil.isBlankOrNull(family)) {
                lookup.add(family);
            }

            String classId = record.classId;
            if (!StringUtil.isBlankOrNull(classId)) {
                lookup.add(classId);
            }

            String commodity = record.commodityId;
            if (!StringUtil.isBlankOrNull(commodity)) {
                lookup.add(commodity);
            }
        });
        Integer count = lookup.size();
        this.logger.info("UNSPSC Lookup Table Build is complete.  Number of UNSPSCs in Lookup: " + count);
    }

    public boolean doesUnspscCodeExist(String unspscCode) {
        if (lookup == null) {
            buildLookupTable();
        }
        return unspscCode.contains(unspscCode);
    }
}
