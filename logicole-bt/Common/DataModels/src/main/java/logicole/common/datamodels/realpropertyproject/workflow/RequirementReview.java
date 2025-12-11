package logicole.common.datamodels.realpropertyproject.workflow;


import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class RequirementReview {
    public String reviewId;
    public String reviewDisplayName;
    public ReviewUser reviewer;
    public ReviewUser issuer;
    public List<ReviewUser> candidateReviewers = new ArrayList<>();
    public boolean isSkipped;
    public List<EReviewOptions> reviewOptions = new ArrayList<>();
    public String reviewSelection;
    public EReviewStatus reviewStatus;
    public String reviewComment;
    public Date dateUpdated;
}
