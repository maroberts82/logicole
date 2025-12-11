package logicole.common.datamodels.asset.classification;

import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

public class AssetClassificationComment {
    public String commentId;
    public String firstName;
    public String lastName;
    public String comment;
    public String userId;

    @LcJsonFormatDate
    public Date created;
}
