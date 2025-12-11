package logicole.servers.communications;

import logicole.common.restserver.JaxRsModuleApplication;

import javax.enterprise.context.ApplicationScoped;
import javax.ws.rs.ApplicationPath;

@ApplicationPath("/")
@ApplicationScoped
public class JaxRsActivator extends JaxRsModuleApplication {

    public JaxRsActivator() {
        super("communications");
        moduleResources.add(CommunicationsMicroservice.class);
        moduleResources.add(CommunicationsAdminMicroservice.class);
        moduleResources.add(CommunicationsResponseMicroservice.class);
        moduleResources.add(CommunicationsSubmitRequestMicroservice.class);
        moduleResources.add(CommunicationsTranslationMicroservice.class);
        moduleResources.add(CommunicationsTransmitMicroservice.class);
        moduleResources.add(DmlssCommunicationsMicroservice.class);
        moduleResources.add(EhrIncomingTrafficMicroservice.class);
        moduleResources.add(EhrOutgoingTrafficMicroservice.class);
        moduleResources.add(EhrTaskHistoryMicroservice.class);
        moduleResources.add(EhrRequestQueueMicroservice.class);
        moduleResources.add(EhrMessagesMicroservice.class);
        moduleResources.add(DmlssEhrMicroservice.class);
        moduleResources.add(EhrEndpointMicroservice.class);
        moduleResources.add(EhrTestMicroservice.class);
        moduleResources.add(CommunicationsXmlValidationMicroservice.class);
        moduleResources.add(MaximoIncomingTrafficMicroservice.class);
        moduleResources.add(IncomingTrafficMicroservice.class);
        moduleResources.add(ResponseAuditMicroservice.class);
        moduleResources.add(EntityGlobalLocationNumberMicroservice.class);
        moduleResources.add(SsoSapTewlsMicroservice.class);
    }
}
