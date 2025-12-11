package logicole.common.datamodels.asset.classification;

import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class AssetClassificationReview {
    public OrganizationRef serviceOrg;
    public Boolean approval;
    @LcJsonFormatDate
    public Date responseDate;
    public String selectedReviewerId;
    public EAssetReviewStatus status;
    public List<AssetClassificationReviewer> reviewers = new ArrayList<>();
    public List<AssetClassificationComment> comments = new ArrayList<>();
}
