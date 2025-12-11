package logicole.servers.spacemanagement;


import logicole.apis.space.IFloorPlanConversionMicroserviceApi;
import logicole.common.datamodels.HealthCheckResult;
import logicole.common.datamodels.notification.EmailMessage;
import logicole.common.datamodels.space.staging.ConversionEmailWrapper;
import logicole.common.servers.servers.Microservice;
import logicole.servers.spacemanagement.business.FloorPlanConversionManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;

@ApplicationScoped
public class FloorPlanConversionMicroservice extends Microservice implements IFloorPlanConversionMicroserviceApi {

    @Inject
    protected FloorPlanConversionManager floorPlanConversionManager;

    public FloorPlanConversionMicroservice() {
        super("Space Management Floor Plan Conversion");
    }

    @Override
    @PostConstruct
    protected void postConstruct(){
        manager = floorPlanConversionManager;
    }

    @Override
    public String convertDxfToSvg(String tempDirectory, String dxfFileName, String stagingFloorPlanId) {
        return floorPlanConversionManager.convertDxfToSvg(tempDirectory, dxfFileName, stagingFloorPlanId);
    }

    @Override
    public EmailMessage getConversionEmailNotification(ConversionEmailWrapper emailWrapper) throws IOException {
        return floorPlanConversionManager.getConversionEmailNotification(emailWrapper);
    }
}
