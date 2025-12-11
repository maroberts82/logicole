package logicole.common.datamodels.asset.lookup;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.datamodels.system.AuthoritativeSourceRef;
import org.bson.codecs.pojo.annotations.BsonIgnore;

@JsonIgnoreProperties(ignoreUnknown = true)
public class MilitaryStandard1691 extends PersistedEntity implements IReferencedData {
    public String amps1;
    public String amps2;
    public String archived;
    public String assignedIndividual;
    public String btuperhour;
    public String cenDepth;
    public String cenHeight;
    public String cenWidth;
    public String comments;
    public String dateAppr;
    public String description;
    public Integer freqReview;
    public String fundsourmhs;
    public String fundsourva;
    public String hertz;
    public String hertzDep;
    public String hertzSwit;
    public String inchesHeight;
    public String inchesWidth;
    public String inDepth;
    public String jsn;
    public String lastModified;
    public String mhsCat;
    public String nomenclature;
    public String nsn;
    public Integer pending;
    public String phase1;
    public String phase2;
    public String unitIssue;
    public String utility1;
    public String utility2;
    public String utility3;
    public String utility4;
    public String utility5;
    public String utility6;
    public String utility7;
    public String vaCat;
    public String volts1;
    public String volts2;
    public String watts1;
    public String watts2;
    public String wctCsiLink;
    public String yearReview;
    public String weightAv;
    public String weightMet;
    public Double identifier;
    public AuthoritativeSourceRef authoritativeSourceRef;
    public OrganizationRef managedByNodeRef;

    @Override
    @JsonIgnore
    @BsonIgnore
    public MilitaryStandard1691Ref getRef() {
        MilitaryStandard1691Ref ref = new MilitaryStandard1691Ref(getId(), jsn);
        return ref;
    }

}
