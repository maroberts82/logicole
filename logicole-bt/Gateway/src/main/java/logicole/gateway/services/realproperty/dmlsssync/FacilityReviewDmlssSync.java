package logicole.gateway.services.realproperty.dmlsssync;

import logicole.common.datamodels.communications.realpropertywrapper.FacilityReviewWrapper;
import logicole.common.datamodels.communications.realpropertywrapper.ERealPropertyAction;
import logicole.common.datamodels.communications.response.InitialCommunicationsResponse;
import logicole.common.datamodels.communications.transmitproperty.RealPropertyDataSyncResponse;
import logicole.common.datamodels.realproperty.facility.Facility;
import logicole.common.datamodels.realproperty.facility.FacilityReview;
import logicole.common.datamodels.realproperty.staging.StagingFacilityReview;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.EDateFormat;
import logicole.common.general.util.string.StringUtil;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class FacilityReviewDmlssSync extends BaseDmlssSync {
    @Inject
    protected ILogger logger;

    public RealPropertyDataSyncResponse syncOne(FacilityReview facilityReview, ERealPropertyAction action) {
        if (action == ERealPropertyAction.NONE){
            return null;
        }
        FacilityReviewWrapper facilityReviewWrapper = new FacilityReviewWrapper(facilityReview, action);

        InitialCommunicationsResponse response = communicationsSubmitRequestService.submitFacilityReviewDataSyncRequest(facilityReviewWrapper);

        return createResponse(facilityReviewWrapper, response);
    }

    public List<RealPropertyDataSyncResponse> syncAll(Facility facility, List<FacilityReview> logicoleReviews) {

        List<RealPropertyDataSyncResponse> responses = new ArrayList<>();

        List<StagingFacilityReview> dmlssReviews = new ArrayList<>();
        try {
            dmlssReviews = dmlssCommunicationsService.getDmlssFacilityReviewRecordsByFacilityId(facility.siteDodaac, facility.dmlssFacilitySerial);
        } catch (ApplicationException e) {
            // purposefully allowing things to proceed so proper failure handling will occur
            logger.debug(String.format("An error occurred getting the facility review records for %s - %s",
                    facility.siteDodaac, e.getMessage()));
        }

        processDeleted(facility, logicoleReviews, dmlssReviews, responses);

        processCreateUpdate(facility, logicoleReviews, dmlssReviews, responses);
        return responses;
    }

    private void processDeleted(Facility facility,
                                List<FacilityReview> logicoleReviews,
                                List<StagingFacilityReview> dmlssReviews,
                                List<RealPropertyDataSyncResponse> responses) {

        for (StagingFacilityReview stagingFacilityReview : dmlssReviews) {
            boolean found = logicoleReviews.stream().anyMatch(review -> (
                    isMatch(review, stagingFacilityReview)
            ));
            if (!found) {
                //actionEnum = RealPropertyAction.DELETE;
                FacilityReview reviewToUpdate = new FacilityReview();
                // These are the fields we need to know to update DMLSS
                reviewToUpdate.setId(facility.getId());
                reviewToUpdate.facilityRef.id = facility.getId();
                reviewToUpdate.reviewDate = EDateFormat.DMLSS.parse(stagingFacilityReview.reviewDate, null);
                reviewToUpdate.facilityRef.siteDodaac = facility.siteDodaac;
                reviewToUpdate.facilityRef.facilityNumber = facility.facilityNumber;
                reviewToUpdate.assetReviewDescription = stagingFacilityReview.assetReviewDescription;
                reviewToUpdate.assetReviewTypeRef.code = stagingFacilityReview.assetReviewTypeRefCode;
                reviewToUpdate.assetReviewTypeRef.title = stagingFacilityReview.assetReviewDescription;
                responses.add(syncOne(reviewToUpdate, ERealPropertyAction.DELETE));
            }
        }
    }

    public boolean isMatch(FacilityReview review, StagingFacilityReview stagingFacilityReview) {
        String logiColeDescription = StringUtil.isEmptyOrNull(review.assetReviewDescription) ? review.assetReviewTypeRef.title : review.assetReviewDescription;
        String dmlssDescription = stagingFacilityReview.assetReviewDescription;

        boolean isMatch = logiColeDescription.equalsIgnoreCase(dmlssDescription)
                && review.reviewDate.equals(EDateFormat.DMLSS.parse(stagingFacilityReview.reviewDate, null));

        return isMatch;
    }

    private void processCreateUpdate(Facility facility,
                                     List<FacilityReview> logicoleReviews,
                                     List<StagingFacilityReview> dmlssReviews,
                                     List<RealPropertyDataSyncResponse> responses) {

        for (FacilityReview logicoleReview : logicoleReviews) {
            boolean found = dmlssReviews.stream().anyMatch(dmlssReview -> (
                    isMatch(logicoleReview, dmlssReview)
            ));
            RealPropertyDataSyncResponse response;
            if (found) {
                response = syncOne(logicoleReview, ERealPropertyAction.UPDATE);
            } else {
                response = syncOne(logicoleReview, ERealPropertyAction.CREATE);
            }
            responses.add(response);
        }

    }
}
