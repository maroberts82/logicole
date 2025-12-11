//
// MigrationVAAppropriationData.js
//
// Update the FundingSource and FundingNode collections in the MongoDb
// finance database using the following collections created during the
// data migration process:
//
// 1.  VAAppropriation - Appropriation and Project/Expense data provided for VA sites.
// 
// To execute (Mongod must be active):
//
// 1.  Save the spreadsheet to a TSV file named "VAAppropriation.tsv".
// 2.  Produce or re-use header file "VAAppropriation_hdr.txt".
// 3.  Import data into MongoDb using
//          "mongoimport --type tsv -d finance -c VAAppropriation --drop --file VAAppropriationData.tsv --columnsHaveTypes --fieldFile VAAppropriationLOG_hdr.txt"
//          from the command prompt (current directory must be where these files are).
// 4.   Execute this JavaScript file from the command prompt using:
//          "mongo C:\workspace\_data\MigrationVAAppropriationData.js"
//

let dbFi = db.getSiblingDB("finance");
let dbOrg = db.getSiblingDB("dmlesOrganization");

let appropCol;
let fundSrcCol;
let fundNodeCol;
let docAppropriation = {};
let currentFinancialSystemRef = "";
let currentDate = new ISODate();

// Finance Line of Acounting Dta
const APPROPRIATION_TYPE = "LOG";
const FUND_ID = "0173MS";
const MAC = "0173";
const DEPT_REG_CD = "036";
const MATC = "OM";
const DURATION = "1";
const START_FY = "2022";
const END_FY = "2022";
const BEGIN_DATE_STR = '2021-10-01 00:00:00';
const END_DATE_STR = '2022-09-30 23:59:59';
const CLOSE_DATE_STR = '2027-09-30 23:59:59';
const FUND_CODE = "XP";
const BUSINESS_EVENT_TYPE = "DISBGF";
const REIMBURSABLE_FLAG = "D";
const ACC = "SPPCGP7A1";
const COST_CENTER = "800300";
const APPORTIONMENT_CODE = "M";
const LIMIT_CODE = "S";
const FUND_SRC_TYPE = "APPROPRIATION"

let numErrors = 0;
let numRecs;
let numWarnings = 0;
let zeroValue = 0.0;

let beginDate = new ISODate(BEGIN_DATE_STR);
let endDate = new ISODate(END_DATE_STR);
let expiredDate = new ISODate(END_DATE_STR);
let closedDate = new ISODate(CLOSE_DATE_STR);

// ***************************************************************************
// *** Update the "FundingSource" collection in the finance database. ***
// ***************************************************************************

print("Starting script");

appropCol = dbFi.getCollection('VAAppropriation');
fundSrcCol = dbFi.getCollection('FundingSource');
fundNodeCol = dbFi.getCollection('FundingNode');

print("\nDocuments in finance.VAAppropriationLog: " + appropCol.count());

appropCol.find({appropriationType: 'LOG'}).forEach(function(docAppropriation) {

	// Process a document from the reference collection.
	try {

        // Locate the FundingSource document if it previously existed.
        docFundingSourceRef = fundSrcCol.findOne(
            {
                "type"                                  : "APPROPRIATION",
                "migrationKey"			                : docAppropriation.site.trim() + ".VALOG"
            }
        );
        
        if (docFundingSourceRef != null) {
            // The document was previously defined, so remove the old one.
            fundSrcCol.deleteOne(
                {
                    "_id"                               : docFundingSourceRef._id
                }
            );
        }
        
        // Locate the FundingNode document if it previously existed.
        docFundingNodeRef = fundNodeCol.findOne(
            {
                "fundingNodeType"                   : "PROJECT",
                "migrationKey"				        : docAppropriation.pcId.trim() + ".VALOG"
            }
        );
        
        if (docFundingNodeRef != null) {
            // The document was previously defined, so remove the old one.
            fundNodeCol.deleteOne(
                {
                    "_id"                               : docFundingNodeRef._id
                }
            );
        }
        
		// Get the site information.
		DoDAAC = docAppropriation.site.trim();
        docSiteOrg = dbOrg.Node.findOne(
            {
                "nodeIdentifier"		    : DoDAAC,
                "nodeTypeRef.name"	        : "Site"
            }
        );
		
		if (docSiteOrg != null) {
            // Make sure we have an ORG name.
            orgName = docSiteOrg.name;
            if ((orgName == null)
            || (orgName == undefined)
            || (orgName.length == 0)) {
                orgName == docSiteOrg.nodeIdentifier;
                print("#warning: Assigning label to name for Org <" + orgName + ">.");
                numWarnings = numWarnings + 1;
            }
            
			// Get the document in the finance.FinancialSystem collection that we
			// need to reference.

			if (docAppropriation.financialSystemRef != currentFinancialSystemRef) {
                docFinancialSystem = null;
                if ( docAppropriation.financialSystemRef === undefined ) {
                    currentFinancialSystemRef = "VA-FMS";
                } else {
                    currentFinancialSystemRef = docAppropriation.financialSystemRef;
                }

				docFinancialSystem = dbFi.FinancialSystem.findOne(
                    {
                        "name"				            : currentFinancialSystemRef
                    }
                );
				if (docFinancialSystem != null) {
					financialSysIdStr = docFinancialSystem._id.valueOf();
				}
			}
		} else {
            print("#error: Site " + DoDAAC + " is not defined in the dmlesOrganization database.");
            numErrors = numErrors + 1;
        }
            
		
		if (docSiteOrg != null && docFinancialSystem != null) {
			
			// Insert a new document into the FundingSource collection.
			r = fundSrcCol.insertOne(
				{ 
					"_metadata"					        : {
                        "createdDate"                   : currentDate,
						"isDeleted"                     : false,
                        "modifiedDate"                  : currentDate
					},
					"migrationKey"			            : docAppropriation.site + ".VALOG",
                    "managedByNodeRef"					: {
						"ancestry"                      : docSiteOrg.treeLocation.current.ancestry,
                        "id"			                : docSiteOrg._id.valueOf(),
						"name"		                    : orgName,
						"nodeIdentifier"		        : docSiteOrg.nodeIdentifier,
                        "versionRef"                    : docSiteOrg.treeLocation.versionRef,
					},
                    "availableBalanceCalculation"       : "defaultAvailableBalanceCalculator",
					"cumulativeFundAmount" 				: zeroValue,
                    "owningOrg"					        : {
						"ancestry"                      : docSiteOrg.treeLocation.current.ancestry,
                        "id"			                : docSiteOrg._id.valueOf(),
						"name"		                    : orgName,
						"nodeIdentifier"		        : docSiteOrg.nodeIdentifier,
                        "versionRef"                    : docSiteOrg.treeLocation.versionRef,
					},
					"financialSystemRef"			    : {
						"id"			                : financialSysIdStr,
						"name"		                    : docFinancialSystem.name
					},
                    "financialSystemFields"             : [],
                    "type"						        : FUND_SRC_TYPE,
					"subType"						    : APPROPRIATION_TYPE,
					"beginDate"                         : beginDate,
					"endDate"                           : endDate,
					"startFiscalYear"				    : START_FY,
					"endFiscalYear"				        : END_FY,
					"duration"					        : NumberInt(docAppropriation.duration.trim()),
					"target"						    : zeroValue,
					"fundIdentification"                : FUND_ID,
					"sloa"                              : {
                        "agencyAccountingId"			: docAppropriation.agencyAccountingId.trim(),
						"availabilityType"			    : "",
						"businessEventType"			    : BUSINESS_EVENT_TYPE,
						"departmentRegular"			    : DEPT_REG_CD,
                        "fundCode"            		    : FUND_CODE,
						"mainAccountCode"     		    : MAC,
						"mainAccountType"     		    : MATC,
						"programYear"					: "",
						"reimbursable"        		    : REIMBURSABLE_FLAG,
						"subAllocationHolder" 		    : ""
					},
					"isEditable"           				: false,
                    "isRollover"                        : true,
					"expiredDate"                       : expiredDate,
					"closedDate"                        : closedDate
				}
            );
			
            // Put this fundingSource document reference in the MigrationCrossReference collection.
			fundingSourceId = r.insertedId;
            fundingSourceIdStr = fundingSourceId.valueOf();
            
			// Build the financialSystemFields array where applicable.
			if (docAppropriation.acc != null
            && docAppropriation.acc.trim().length > 0) {
				fundSrcCol.updateOne(
					{
                        "_id"						    : fundingSourceId
                    },
					{
                        $addToSet                       : {
                            "financialSystemFields"     : {
                                "isEditable"            : false,
								"name"			        : "accountingClassificationCode",
								"value"			        : docAppropriation.acc.trim()
							}
						}
					}
				);
			}
			
			if (docAppropriation.costCenter != null
            && docAppropriation.costCenter.trim().length > 0) {
				fundSrcCol.updateOne(
					{
                        "_id"						    : fundingSourceId
                    },
					{
                        $addToSet                       : {
                            "financialSystemFields"     : {
								"isEditable"            : false,
								"name"			        : "costCenter",
								"value"			        : docAppropriation.costCenter.trim()
							}
						}
					}
				);
			}
			
			if (docAppropriation.aportionmentCode != null
            && docAppropriation.aportionmentCode.trim().length > 0) {
                fundSrcCol.updateOne(
					{
                        "_id"						    : fundingSourceId
                    },
					{
                        $addToSet                       : {
                            "financialSystemFields"     : {
								"isEditable"            : false,
								"name"			        : "apportionmentCode",
								"value"			        : docAppropriation.aportionmentCode.trim()
							}
						}
					}
				);
			}
			
			if (docAppropriation.limitCode != null
			&& docAppropriation.limitCode.trim().length > 0) {
				fundSrcCol.updateOne(
					{
                        "_id"						    : fundingSourceId
                    },
					{
                        $addToSet                       : {
                            "financialSystemFields"     : {
								"isEditable"            : false,
								"name"			        : "limitCode",
								"value"			        : docAppropriation.limitCode.trim()
							}
						}
					}
				);
			}
			
			// ***************************************************************************
            // Let's create a new document in the FundingNode collection.
            // ***************************************************************************
            
            //print("#info: Site " + DoDAAC + " creating project " + docAppropriation.pcId);
            r = fundNodeCol.insertOne (
                {
                    "_metadata"					        : {
                        "createdDate"                   : currentDate,
						"isDeleted"                     : false,
                        "modifiedDate"                  : currentDate
					},
					"name"						        : docAppropriation.pcId.trim(),
                    "description"					    : docAppropriation.pcName.trim(),
                    "migrationKey"				        : docAppropriation.pcId.trim() + ".VALOG",
                    "managedByNodeRef"					: {
						"ancestry"                      : docSiteOrg.treeLocation.current.ancestry,
                        "id"			                : docSiteOrg._id.valueOf(),
						"name"		                    : orgName,
						"nodeIdentifier"		        : docSiteOrg.nodeIdentifier,
                        "versionRef"                    : docSiteOrg.treeLocation.versionRef,
					},
                    "target"						    : zeroValue,
                    "fiscalYear"                        : START_FY,
                    "fundingNodeType"				    : "PROJECT",
                    "fundingSourceRefs"                 : [],
                    "isDefault"                         : null,
                    "balances"					        : {
                        "commitments"				    : zeroValue,
                        "obligations"				    : zeroValue,
                        "credits"					    : zeroValue,
                        "nSales"					    : zeroValue,
                        "rSales"					    : zeroValue,
                        "expenses"				        : zeroValue,
                        "surcharges"				    : zeroValue,
                        "total"                         : zeroValue,
                        "availableBalance"              : zeroValue
                    },
                    "expiredDate"					    : expiredDate,
                    "closedDate"					    : closedDate,
                    "categories"                        : [],
                    "children"                          : [],
                    "usage"                             : []
                }
            );
            
            // Put this fundingNode document reference in the MigrationCrossReference collection.
            fundingNodeId = r.insertedId;
            fundingNodeIdStr = fundingNodeId.valueOf();
            //print("#info: Site " + DoDAAC + " creating project " + fundingNodeIdStr);
            
            // Re-fetch the new FundingNode document we just created.
            docFundingNode = null;
            docFundingNode = fundNodeCol.findOne(
                {
                    "_id"                               : fundingNodeId
                }
            );
            
            // Get the FundingSource document created earlier
            docFundingSource = null;
            docFundingSource = fundSrcCol.findOne(
                {
                    "_id"                                   : fundingSourceId
                }
            );
            
            if ((docFundingSource != null) && (docFundingNode != null)) {
                // Add the referenced FundingSource to this FundingNode's list.
                fundNodeCol.updateOne(
                    {
                        "_id" 				                : fundingNodeId
                    },
                    {
                        $addToSet                               : {
                            "fundingSourceRefs"	                : {
                                "availableBalanceCalculation"   : "defaultAvailableBalanceCalculator",
                                "beginDate"			            : docFundingSource.beginDate,
                                "endDate"			            : docFundingSource.endDate,
                                "financialSystemRef"            : docFundingSource.financialSystemRef,
                                "id"                            : docFundingSource._id.valueOf(),
                                "owningOrg"                     : docFundingSource.owningOrg,
                                "sloa"				            : docFundingSource.sloa,
                                "subType"                       : docFundingSource.subType,
                                "type"			                : docFundingSource.type
                            }
                        }
                    }
                );
            }
            
            // ***************************************************************************
            // Let's create a new child in the FundingNode document.
            // ***************************************************************************
            
            r = dbFi.FundingNodeChild.insertOne (
                {
                    "name"						        : docAppropriation.ecId.trim(),
                    "description"				        : docAppropriation.ecName.trim(),
                    "target"					        : zeroValue,
                    "fiscalYear"                        : START_FY,
                    "fundingNodeType"			        : "EXPENSE",
                    "fundingSourceRef"	                : {
                        "availableBalanceCalculation"   : "defaultAvailableBalanceCalculator",
                        "beginDate"			            : docFundingSource.beginDate,
                        "endDate"			            : docFundingSource.endDate,
                        "financialSystemRef"            : docFundingSource.financialSystemRef,
                        "id"                            : docFundingSource._id.valueOf(),
                        "owningOrg"                     : docFundingSource.owningOrg,
                        "sloa"				            : docFundingSource.sloa,
                        "subType"                       : docFundingSource.subType,
                        "type"			                : docFundingSource.type
                    },
                    "isDefault"                         : false,
                    "categories"                        : [],
                    "children"                          : [],
                    "balances"					        : {
                        "commitments"			        : zeroValue,
                        "obligations"			        : zeroValue,
                        "credits"				        : zeroValue,
                        "nSales"				        : zeroValue,
                        "rSales"				        : zeroValue,
                        "expenses"				        : zeroValue,
                        "surcharges"			        : zeroValue,
                        "total"                         : zeroValue,
                        "availableBalance"              : zeroValue
                    },
                    "expiredDate"				        : expiredDate,
                    "closedDate"				        : closedDate
                }
            );
            
            fundingNodeChildId = r.insertedId;
            fundingNodeChildIdStr = fundingNodeChildId.valueOf();
            
            // Build the Fund Usage list.
            dbFi.FundingNodeChild.updateOne(
                {
                    "_id" 				                : fundingNodeChildId
                },
                {
                    $addToSet                           : {
                        "usage"                         : "Logistics Fund"
                    }
                }
            );
            
            dbFi.FundingNodeChild.updateOne(
                {
                    "_id" 				                : fundingNodeChildId
                },
                {
                    $addToSet                           : {
                        "usage"                         : "Non-Pharmacy"
                    }
                }
            );
            
            dbFi.FundingNodeChild.updateOne(
                {
                    "_id" 				                : fundingNodeChildId
                },
                {
                    $addToSet                           : {
                        "usage"                         : "Pharmacy"
                    }
                }
            );
            
            // Get the Org LOG buyer.
            authorizedOrgIdStr = null;
            docAuthorizedOrg = dbOrg.Node.findOne(
                {
                    "nodeIdentifier"		    : DoDAAC,
                    "nodeTypeRef.name"	        : "Customer"
                }
            );
            if (docAuthorizedOrg != null) {
                authorizedOrgIdStr = docAuthorizedOrg._id.valueOf();
                // Make sure we have an ORG name.
                orgName = docAuthorizedOrg.name;
                if ((orgName == null)
                || (orgName == undefined)
                || (orgName.length == 0)) {
                    orgName == docAuthorizedOrg.nodeIdentifier;
                    print("#warning: Assigning label to name for Org <" + orgName + ">.");
                    numWarnings = numWarnings + 1;
                }
            } else {
                print("#error: Authorized Org <" + DoDAAC
                    + "> is not defined in the dmlesOrganization database.");
                numErrors = numErrors + 1;
            }
            
            // Push this Authorized Buyer onto the "authorizedOrgs" list of the FundingNodeChild.
            dbFi.FundingNodeChild.updateOne(
                {
                    "_id": fundingNodeChildId
                },
                {
                    $addToSet: {
                        "authorizedOrgs": {
                            "isDefault": false,
                            "nodeRef": {
                                "ancestry": docAuthorizedOrg.treeLocation.current.ancestry,
                                "id": authorizedOrgIdStr,
                                "name": orgName,
                                "nodeIdentifier": docAuthorizedOrg.nodeIdentifier,
                                "versionRef": docAuthorizedOrg.treeLocation.versionRef,

                            }
                        }
                    }
                }
            );
            
            // Get the FundingSource document created earlier
            docFundingNodeChild = null;
            docFundingNodeChild = dbFi.FundingNodeChild.findOne(
                {
                    "_id": fundingNodeChildId
                }
            );
            
            if (docFundingNodeChild.fundingSourceRef.id != null
            && docFundingNodeChild.authorizedOrgs.length > 0) {
                //print("#info: Site " + DoDAAC + " creating expense " + docFundingNodeChild._id.valueOf());
                dbFi.FundingNode.updateOne(
                    {
                        "_id"			                : fundingNodeId
                    },
                    {
                        $addToSet                       : {
                            "children"                  : {
                                "id"					: docFundingNodeChild._id.valueOf(),
                                "name"					: docFundingNodeChild.name,
                                "description"			: docFundingNodeChild.description,
                                "target"				: docFundingNodeChild.target,
                                "fiscalYear"			: docFundingNodeChild.fiscalYear,
                                "fundingNodeType"		: docFundingNodeChild.fundingNodeType,
                                "isDefault"             : docFundingNodeChild.isDefault,
                                "fundingSourceRef"      : docFundingNodeChild.fundingSourceRef,
                                "authorizedOrgs"		: docFundingNodeChild.authorizedOrgs,
                                "balances"				: docFundingNodeChild.balances,
                                "categories"		    : docFundingNodeChild.categories,
                                "children"		        : docFundingNodeChild.children,
                                "closedDate"			: docFundingNodeChild.closedDate,
                                "expiredDate"			: docFundingNodeChild.expiredDate,
                                "usage"                 : docFundingNodeChild.usage
                            }
                        }
                    }
                );
            } else
                
            if (docFundingNodeChild.fundingSourceRef.id != null
            && docFundingNodeChild.authorizedOrgs.length == 0) {
                dbFi.FundingNode.updateOne(
                    {
                        "_id"					        : fundingNodeId
                    },
                    {
                        $addToSet                       : {
                            "children"                  : {
                                "id"					: docFundingNodeChild._id.valueOf(),
                                "name"					: docFundingNodeChild.name,
                                "description"			: docFundingNodeChild.description,
                                "target"				: docFundingNodeChild.target,
                                "fiscalYear"			: docFundingNodeChild.fiscalYear,
                                "fundingNodeType"		: docFundingNodeChild.fundingNodeType,
                                "isDefault"             : docFundingNodeChild.isDefault,
                                "fundingSourceRef"	    : docFundingNodeChild.fundingSourceRef,
                                "authorizedOrgs"		: [],
                                "balances"				: docFundingNodeChild.balances,
                                "categories"		    : docFundingNodeChild.categories,
                                "children"		        : docFundingNodeChild.children,
                                "closedDate"			: docFundingNodeChild.closedDate,
                                "expiredDate"			: docFundingNodeChild.expiredDate,
                                "retiredDate"			: docFundingNodeChild.retiredDate,
                                "usage"                 : docFundingNodeChild.usage
                            }
                        }
                    }
                );
                
                print("#warning: Expense Center <" + docFundingNodeChild.name
                    + "> does not have a valid reference to the Authorized Org.");
                numWarnings = numWarnings + 1;
            } else {
                print("#warning: Expense Center <" + docFundingNodeChild.name
                    + "> does not have a valid reference to the Funding Source.");
                numWarnings = numWarnings + 1;
            }
 		}
	}
	
	catch (e) {
		print(e);
	}
});

dbFi.VAAppropriation.drop();
dbFi.FundingNodeChild.drop();
print("   - the collection (FundingSource) now contains " + fundSrcCol.count() + " documents.");
print("   - the collection (FundingNode) now contains " + fundNodeCol.count() + " documents.");
print("\nNumber of errors: " + numErrors + ".");
print("Number of warnings: " + numWarnings + ".") ;
print("\nRun complete!");

// End of script.
