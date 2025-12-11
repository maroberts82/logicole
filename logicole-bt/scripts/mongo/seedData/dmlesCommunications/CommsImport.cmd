mongoimport  --mode upsert --db dmlesCommunications --collection ProcessCode --file dmlesCommunications\ProcessCode.json --host localhost --port 27017 --drop
mongoimport  --mode upsert --db dmlesCommunications --collection ImageData --file dmlesCommunications\ImageData.json --host localhost --port 27017 --drop

mongoimport  --mode upsert --db dmlesCommunications --collection X12CodeField --file dmlesCommunications\X12CodeField.json --host localhost --port 27017 --drop
mongoimport  --mode upsert --db dmlesCommunications --collection X12CodeValue --file dmlesCommunications\X12CodeValue.json --host localhost --port 27017 --drop
mongoimport  --mode upsert --db dmlesCommunications --collection X12DataFieldReference --file dmlesCommunications\X12DataFieldReference.json --host localhost --port 27017 --drop
mongoimport  --mode upsert --db dmlesCommunications --collection X12DataField --file dmlesCommunications\X12DataField.json --host localhost --port 27017 --drop
mongoimport  --mode upsert --db dmlesCommunications --collection X12Document --file dmlesCommunications\X12Document.json --host localhost --port 27017 --drop
mongoimport  --mode upsert --db dmlesCommunications --collection X12Element --file dmlesCommunications\X12Element.json --host localhost --port 27017 --drop
mongoimport  --mode upsert --db dmlesCommunications --collection X12Group --file dmlesCommunications\X12Group.json --host localhost --port 27017 --drop

mongoimport  --mode upsert --db dmlesCommunications --collection TransmitProperty --file dmlesCommunications\TransmitProperty.json --host localhost --port 27017 --drop

mongoimport  --mode upsert --db dmlesCommunications --collection HttpEndpointLog --file dmlesCommunications\HttpEndpointLog.json --host localhost --port 27017 --drop
mongoimport  --mode upsert --db dmlesCommunications --collection EhrTaskHistoryRecord --file dmlesCommunications\EhrTaskHistoryRecord.json --host localhost --port 27017 --drop
mongoimport  --mode upsert --db dmlesCommunications --collection WebServiceClientLog --file dmlesCommunications\WebServiceClientLog.json --host localhost --port 27017 --drop
mongoimport  --mode upsert --db dmlesCommunications --collection WebServiceClientConfig --file dmlesCommunications\WebServiceClientConfig.json --host localhost --port 27017 --drop
mongoimport  --mode upsert --db dmlesCommunications --collection EhrRequestQueueRecord --file dmlesCommunications\EhrRequestQueueRecord.json --host localhost --port 27017 --drop
mongoimport  --mode upsert --db dmlesCommunications --collection EhrPurchaseOrderHistory --file dmlesCommunications\EhrPurchaseOrderHistory.json --host localhost --port 27017 --drop
mongoimport  --mode upsert --db dmlesCommunications --collection EhrPurchaseOrderStatusHistory --file dmlesCommunications\EhrPurchaseOrderStatusHistory.json --host localhost --port 27017 --drop
mongoimport  --mode upsert --db dmlesCommunications --collection EhrEndpoint --file dmlesCommunications\EhrEndpoint.json --host localhost --port 27017 --drop
REM mongoimport  --mode upsert --db dmlesCommunications --collection CommunicationsDmlssHost --file dmlesCommunications\CommunicationsDmlssHost.json --host localhost --port 27017 --drop

mongoimport  --mode upsert --db dmlesCommunications --collection AuthTokenCache --file dmlesCommunications\AuthTokenCache.json --host localhost --port 27017 --drop
mongoimport  --mode upsert --db dmlesCommunications --collection CommsSequence --file dmlesCommunications\CommsSequence.json --host localhost --port 27017 --drop

mongoimport  --mode upsert --db dmlesCommunications --collection CommunicationsMaximoResponse --file dmlesCommunications\CommunicationsMaximoResponse.json --host localhost --port 27017 --drop

mongoimport  --mode upsert --db dmlesCommunications --collection CommunicationResponse --file dmlesCommunications\CommunicationResponse.json --host localhost --port 27017 --drop

mongoimport  --mode upsert --db dmlesCommunications --collection EntityGlobalLocationNumber --file dmlesCommunications\EntityGlobalLocationNumber.json --host localhost --port 27017 --drop

mongoimport  --mode upsert --db dmlesCommunications --collection Configuration --file dmlesCommunications\Configuration.json --host localhost --port 27017 --drop

call dmlesCommunicationsCreateIndexes.cmd