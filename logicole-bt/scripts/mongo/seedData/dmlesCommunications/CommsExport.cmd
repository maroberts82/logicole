mongoexport --db dmlesCommunications --collection ProcessCode --sort "{_id: 1}" --out dmlesCommunications\ProcessCode.json
mongoexport --db dmlesCommunications --collection ImageData --sort "{_id: 1}" --out dmlesCommunications\ImageData.json

mongoexport --db dmlesCommunications --collection X12CodeField --sort "{_id: 1}" --out dmlesCommunications\X12CodeField.json
mongoexport --db dmlesCommunications --collection X12CodeValue --sort "{_id: 1}" --out dmlesCommunications\X12CodeValue.json
mongoexport --db dmlesCommunications --collection X12DataFieldReference --sort "{_id: 1}" --out dmlesCommunications\X12DataFieldReference.json
mongoexport --db dmlesCommunications --collection X12DataField --sort "{_id: 1}" --out dmlesCommunications\X12DataField.json
mongoexport --db dmlesCommunications --collection X12Document --sort "{_id: 1}" --out dmlesCommunications\X12Document.json
mongoexport --db dmlesCommunications --collection X12Element --sort "{_id: 1}" --out dmlesCommunications\X12Element.json
mongoexport --db dmlesCommunications --collection X12Group --sort "{_id: 1}" --out dmlesCommunications\X12Group.json

mongoexport --db dmlesCommunications --collection TransmitProperty --sort "{_id: 1}" --out dmlesCommunications\TransmitProperty.json

mongoexport --db dmlesCommunications --collection HttpEndpointLog --sort "{_id: 1}" --out dmlesCommunications\HttpEndpointLog.json
mongoexport --db dmlesCommunications --collection EhrTaskHistoryRecord --sort "{_id: 1}" --out dmlesCommunications\EhrTaskHistoryRecord.json
mongoexport --db dmlesCommunications --collection WebServiceClientLog --sort "{_id: 1}" --out dmlesCommunications\WebServiceClientLog.json
mongoexport --db dmlesCommunications --collection WebServiceClientConfig --sort "{_id: 1}" --out dmlesCommunications\WebServiceClientConfig.json
mongoexport --db dmlesCommunications --collection EhrRequestQueueRecord --sort "{_id: 1}" --out dmlesCommunications\EhrRequestQueueRecord.json
mongoexport --db dmlesCommunications --collection EhrPurchaseOrderHistory --sort "{_id: 1}" --out dmlesCommunications\EhrPurchaseOrderHistory.json
mongoexport --db dmlesCommunications --collection EhrPurchaseOrderStatusHistory --sort "{_id: 1}" --out dmlesCommunications\EhrPurchaseOrderStatusHistory.json
mongoexport --db dmlesCommunications --collection EhrEndpoint --sort "{_id: 1}" --out dmlesCommunications\EhrEndpoint.json
mongoexport --db dmlesCommunications --collection CommunicationsDmlssHost --sort "{_id: 1}" --out dmlesCommunications\CommunicationsDmlssHost.json

mongoexport --db dmlesCommunications --collection AuthTokenCache --sort "{_id: 1}" --out dmlesCommunications\AuthTokenCache.json
mongoexport --db dmlesCommunications --collection CommsSequence --sort "{_id: 1}" --out dmlesCommunications\CommsSequence.json

mongoexport --db dmlesCommunications --collection CommunicationsMaximoResponse --sort "{_id: 1}" --out dmlesCommunications\CommunicationsMaximoResponse.json

mongoexport --db dmlesCommunications --collection CommunicationResponse --sort "{_id: 1}" --out dmlesCommunications\CommunicationResponse.json

mongoexport --db dmlesCommunications --collection EntityGlobalLocationNumber --sort "{_id: 1}" --out dmlesCommunications\EntityGlobalLocationNumber.json

mongoexport --db dmlesCommunications --collection Configuration --sort "{_id: 1}" --out dmlesCommunications\Configuration.json