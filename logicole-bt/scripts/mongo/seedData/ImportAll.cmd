:initialize
@echo off
echo Running 3.0.0 ImportAll.cmd...
(
start /D "asset\" AssetImport.cmd
start /D "catalog\" catalogImport.cmd
start /D "delivery\" DeliveryImport.cmd
start /D "dmlesOrganization\" OrgImport.cmd
::start /D "dmlesUser\" UserImport.cmd
start /D "finance\" FinanceImport.cmd
start /D "finance\" FinanceImport - MAC.cmd
start /D "inventory\" InventoryImport.cmd
start /D "maintenance\" MaintenanceImport.cmd
start /D "order\" OrderImport.cmd
start /D "receipt\" receiptImport.cmd
start /D "realPropertyPlan\" realPropertyPlanImport.cmd
start /D "realPropertySection\" realPropertySectionImport.cmd
start /D "sale\" SaleImport.cmd
start /D "spaceManagement\" SpaceImport.cmd
start /D "assemblage\" AssemblageImport.cmd
start /D "dmlesSystem\" SystemImport.cmd
) | set /P "="
