import {Observable, of} from 'rxjs';
import {SlepProject} from '../../models/slep-project';
import {SlepLot} from '../../models/slep-lot';
import {Metadata} from '../../../../models/metadata.model';
import {Attachment} from '@lc-app-models';

export class ProjectManagementApiMockService {

  constructor() {
  }

  public getProjectList(includeAction: boolean): Observable<SlepProject[]> {
    let projectList;

    projectList = [
      {
        action: [
          'View',
          'Edit'
        ],
        comment: 'DOD NEW DIAZEPAM INJ; MORPHINE INJ & PI TABS',
        endDate: '',
        estimatedFdaCostAmt: 32000,
        finalFdaCostAmt: 0,
        projectId: '2018-59',
        status: 'Initiated',
        startDate: '08/15/2018'
      },
      {
        action: [
          'View',
          'Edit',
          'Verify'
        ],
        comment: '',
        endDate: '',
        estimatedFdaCostAmt: 112326.23,
        finalFdaCostAmt: '',
        projectId: '2018DdS006',
        status: 'Initiated',
        startDate: '10/09/2018'
      },
      {
        action: [
          'View',
          'Edit'
        ],
        comment: '',
        endDate: '',
        estimatedFdaCostAmt: 52000,
        finalFdaCostAmt: 52000,
        projectId: '2018-35',
        status: 'Initiated',
        startDate: '04/11/2018',
      }
    ];

    return of(projectList);
  }

  public getProjectDetails(projectId: string, retrieveOnlyLotsReadyToBeVerified: boolean): Observable<SlepProject> {
    let projectDetails;

    if (retrieveOnlyLotsReadyToBeVerified) {
      projectDetails = {
        comment: '',
        estimatedFdaCostAmt: 112326.23,
        finalFdaCostAmt: 0,
        lotNumbers: [
          {
            fdaDecision: 'TESTED - EXTENDED',
            fdaDecisionDate: '10/09/2018',
            fdaStatus: 'TESTED - EXTENDED',
            lotNumberInfo: {
              createdBy: 'JMAR',
              _metadata: new Metadata(),
              expDate: '11/30/2016',
              currentProjectId: '2018DdS006',
              lotNum: '34004063B',
              status: 'TESTING',
              manufacturer: 'TEVA PHARMACEUTICALS',
              ndc: '00172-3626-70',
              nomenclature: 'DOXYCYCLINE HYCLATE TABLETS USP 100MG 500 TABLETS PER BOTTLE',
              nsn: '6505-01-153-4335',
              origExpDate: '07/31/2014',
              previousProjectId: '2014-53',
              recentProjectId: '2018DdS006',
              searchNdc: '00172362670'
            },
            newExpDate: '02/04/2019'
          }
        ],
        projectId: '2018DdS006',
        status: 'Initiated',
        startDate: '10/09/2018',
        updatedBy: 'Stull, Diane',
        updatedDate: 1539093960079
      };
    } else if (projectId === '2018-59') {
      projectDetails = {
        comment: 'DOD NEW DIAZEPAM INJ; MORPHINE INJ & PI TABS',
        estimatedFdaCostAmt: 32000,
        finalFdaCostAmt: 0,
        lotNumbers: [
          {
            comment: 'CDC retest (5th test atropine and 2PAM autoinjectors)',
            fdaDecision: 'TESTING',
            fdaStatus: 'TESTING',
            lotNumberInfo: {
              approvedBy: 'ELLEN KAVANAGH',
              approvedDate: 1123718400000,
              createdBy: 'ELLEN KAVANAGH',
              _metadata: new Metadata(),
              expDate: '11/30/2018',
              currentProjectId: '2018-56',
              lotNum: '5S4034',
              status: 'TESTING',
              manufacturer: 'MERIDIAN MEDICAL TECHNOLOGIES, INC',
              ndc: '11704-0106-01',
              nomenclature: 'ATROPINE INJECTION AQUEOUS TYPE 0.7ML SYRINGE WITH NEEDLE',
              nsn: '6505-00-926-9083',
              origExpDate: '02/28/2010',
              recentProjectId: '2018-56',
              searchNdc: '11704010601'
            },
            verifiedBy: '-'
          },
          {
            comment: 'CDC retest (5th test atropine and 2PAM autoinjectors)',
            fdaDecision: 'TESTING',
            fdaStatus: 'TESTING',
            lotNumberInfo: {
              approvedBy: 'ELLEN KAVANAGH',
              approvedDate: 1123718400000,
              createdBy: 'ELLEN KAVANAGH',
              _metadata: new Metadata(),
              expDate: '11/30/2018',
              currentProjectId: '2018-56',
              lotNum: '5S4035',
              status: 'TESTING',
              manufacturer: 'MERIDIAN MEDICAL TECHNOLOGIES, INC',
              ndc: '11704-0106-01',
              nomenclature: 'ATROPINE INJECTION AQUEOUS TYPE 0.7ML SYRINGE WITH NEEDLE',
              nsn: '6505-00-926-9083',
              origExpDate: '02/28/2010',
              recentProjectId: '2018-56',
              searchNdc: '11704010601'
            },
            verifiedBy: '-'
          }
        ],
        projectId: '2018-59',
        status: 'Initiated',
        startDate: '08/15/2018',
        updatedBy: 'JMARDM_INV.SLEP_PROJECT',
        updatedDate: 1535359676000
      };
    } else if (projectId === '2018DdS006') {
      projectDetails = {
        comment: '',
        estimatedFdaCostAmt: 112326.23,
        finalFdaCostAmt: 0,
        lotNumbers: [
          {
            fdaDecision: 'TESTED - EXTENDED',
            fdaDecisionDate: '10/09/2018',
            fdaStatus: 'TESTED - EXTENDED',
            lotNumberInfo: {
              createdBy: 'JMAR',
              _metadata: new Metadata(),
              expDate: '11/30/2016',
              currentProjectId: '2018DdS006',
              lotNum: '34004063B',
              status: 'TESTING',
              manufacturer: 'TEVA PHARMACEUTICALS',
              ndc: '00172-3626-70',
              nomenclature: 'DOXYCYCLINE HYCLATE TABLETS USP 100MG 500 TABLETS PER BOTTLE',
              nsn: '6505-01-153-4335',
              origExpDate: '07/31/2014',
              previousProjectId: '2014-53',
              recentProjectId: '2018DdS006',
              searchNdc: '00172362670'
            },
            newExpDate: '02/04/2019'
          },
          {
            fdaDecision: 'TESTING',
            fdaStatus: 'TESTING',
            lotNumberInfo: {
              comment: 'DATA LOADED FROM SNS SPREADSHEET.',
              createdBy: 'MINDY SCRUGGS',
              _metadata: new Metadata(),
              expDate: '01/31/2016',
              currentProjectId: '2018DdS006',
              lotNum: '64697A',
              status: 'TESTING',
              manufacturer: 'WEST-WARD PHARMACEUTICAL CORP',
              ndc: '00143-2112-05',
              nomenclature: 'DOXYCYCLINE HYCLATE TABLETS USP 100MG 500 TABLETS PER BOTTLE',
              nsn: '6505-01-153-4335',
              origExpDate: '12/31/2009',
              previousProjectId: '2014-09',
              recentProjectId: '2018DdS006',
              searchNdc: '00143211205'
            }
          }
        ],
        projectId: '2018DdS006',
        status: 'Initiated',
        startDate: '10/09/2018',
        updatedBy: 'Stull, Diane',
        updatedDate: 1539093960079
      };
    } else if (projectId === '2018-35') {
      projectDetails = {
        estimatedFdaCostAmt: 52000,
        endDate: '08/11/2018',
        finalFdaCostAmt: 52000,
        lotNumbers: [
          {
            fdaDecision: 'TESTED - EXTENDED',
            fdaDecisionDate: '05/03/2018',
            fdaStatus: 'TESTED - EXTENDED',
            lotNumberInfo: {
              comment: '-- STATUS UPDATED BY LOT STATUS SPREADSHEET',
              createdBy: 'MINDY SCRUGGS',
              _metadata: new Metadata(),
              currentProjectId: '2018-35',
              expDate: '05/31/2020',
              lotNum: '0S4402',
              manufacturer: 'MERIDIAN MEDICAL TECHNOLOGIES, INC',
              ndc: '11704-0106-01',
              nomenclature: 'ATROPINE INJECTION AQUEOUS TYPE 0.7ML SYRINGE WITH NEEDLE',
              nsn: '6505-00-926-9083',
              origExpDate: '05/31/2015',
              recentProjectId: '2018-35',
              searchNdc: '1704010601',
              status: 'ELIGIBLE FOR TESTING',
            },
            newExpDate: '05/31/2020',
            verifiedBy: 'Alexander, Sarah',
            verifiedDate: 1541531594335
          },
          {
            fdaDecision: 'TESTED - EXTENDED',
            fdaDecisionDate: '05/03/2018',
            fdaStatus: 'TESTED - EXTENDED',
            lotNumberInfo: {
              comment: '-- STATUS UPDATED BY LOT STATUS SPREADSHEET',
              createdBy: 'MINDY SCRUGGS',
              _metadata: new Metadata(),
              currentProjectId: '2018-35',
              expDate: '05/31/2020',
              lotNum: '0S4403',
              manufacturer: 'MERIDIAN MEDICAL TECHNOLOGIES, INC',
              ndc: '11704-0106-01',
              nomenclature: 'ATROPINE INJECTION AQUEOUS TYPE 0.7ML SYRINGE WITH NEEDLE',
              nsn: '6505-00-926-9083',
              origExpDate: '05/31/2015',
              recentProjectId: '2018-35',
              searchNdc: '11704010601',
              status: 'TESTED - EXTENDED'
            },
            newExpDate: '05/31/2020',
            verifiedBy: 'Alexander, Sarah',
            verifiedDate: 1541531594335
          }
        ],
        projectId: '2018-35',
        startDate: '04/11/2018',
        status: 'Initiated',
        updatedBy: 'Alexander, Sarah',
        updatedDate: 1541531594335
      };
    } else {
      projectDetails = {
        estimatedFdaCostAmt: 200,
        endDate: '08/11/2020',
        finalFdaCostAmt: 200,
        lotNumbers: [
          {
            fdaDecision: 'TESTED - EXTENDED',
            fdaDecisionDate: '05/03/2020',
            fdaStatus: 'TESTED - EXTENDED',
            lotNumberInfo: {
              comment: '-- STATUS UPDATED BY LOT STATUS SPREADSHEET',
              createdBy: 'MINDY SCRUGGS',
              _metadata: new Metadata(),
              currentProjectId: '2020-35',
              expDate: '05/31/2020',
              lotNum: '0S4402',
              manufacturer: 'MERIDIAN MEDICAL TECHNOLOGIES, INC',
              ndc: '11704-0106-01',
              nomenclature: 'ATROPINE INJECTION AQUEOUS TYPE 0.7ML SYRINGE WITH NEEDLE',
              nsn: '6505-00-926-9083',
              origExpDate: '05/31/2015',
              recentProjectId: '2020-35',
              searchNdc: '1704010601',
              status: 'ELIGIBLE FOR TESTING',
            },
            newExpDate: '05/31/2020',
            verifiedBy: 'Alexander, Sarah',
            verifiedDate: 1541531594335
          }
        ],
        projectId: '2018-35',
        startDate: '04/11/2018',
        status: 'Initiated',
        updatedBy: 'Alexander, Sarah',
        updatedDate: 1541531594335
      };
    }

    return of(projectDetails);
  }

  public getAddableLotNumbers(): Observable<SlepLot[]> {
    let addableLotList;

    addableLotList = [
      {
        expDate: '06/30/2018',
        lotNum: '67570A',
        manufacturer: 'WESTWARD PHARMACEUTICAL CORP.',
        ndc: '00143-3142-05',
        nomenclature: 'DOXYCYCLINE HYCLATE CAPSULES USP 100MG 500 CAPSULES PER BOTTLE',
        nsn: '6505-00-009-5063',
        origExpDate: '01/31/2014',
        status: 'ELIGIBLE FOR TESTING'
      },
      {
        expDate: '12/01/2019',
        lotNum: 'GV3080',
        manufacturer: 'SANDOZ',
        ndc: '00781-1205-01',
        nomenclature: 'PENICILLIN V POTASSIUM 250MG TABLETS (EQV TO 400,000 UNITS) 100 TABS PER BOTTLE',
        nsn: '6505-00-149-0141',
        origExpDate: '12/01/2019',
        status: 'ELIGIBLE FOR TESTING'
      }
    ];

    return of(addableLotList);
  }

  public addProject(project: any): Observable<any> {
    return of(0);
  }

  public editProject(project: any): Observable<any> {
    return of(0);
  }

  public verifyProject(project: any): Observable<any> {
    return of(0);
  }

  public flattenProjectDetailsData(data: any) {
    const result: any = [];
    const lotData: any = data.lotNumbers;

    if (lotData) {
      for (let i = 0; i < lotData.length; i++) {
        const row: any = lotData[i].lotNumberInfo;
        row.fdaStatus = lotData[i].fdaStatus;
        row.newExpDate = lotData[i].newExpDate;
        row.fdaDecision = lotData[i].fdaDecision;
        row.fdaDecisionDate = lotData[i].fdaDecisionDate;
        row.verifiedBy = lotData[i].verifiedBy;
        if (lotData[i].verifiedDate != null) {
          row.verifiedDate = lotData[i].verifiedDate;
        }

        result.push(row);
      }
    }

    return result;
  }

  public unflattenProjectDetailsData(project: SlepProject, data: Array<any>) {
    const result: any = {
      'comment': project.comment,
      'endDate': project.endDate,
      'estimatedFdaCostAmt': project.estimatedFdaCostAmt,
      'finalFdaCostAmt': project.finalFdaCostAmt,
      'lotNumbers': [],
      'projectId': project.projectId,
      'status': project.status,
      'startDate': project.startDate
    };

    for (let i = 0; i < data.length; i++) {
      result.lotNumbers.push({
        'fdaDecision': data[i].fdaDecision ? data[i].fdaDecision : null,
        'fdaDecisionDate': data[i].fdaDecisionDate ? data[i].fdaDecisionDate : null,
        'fdaStatus': data[i].fdaStatus ? data[i].fdaStatus : null,
        'lotNumberInfo': {
          'nsn': data[i].nsn,
          'lotNum': data[i].lotNum
        },
        'newExpDate': data[i].newExpDate ? data[i].newExpDate : null,
      });
    }

    return result;
  }

  public getMaxUploadSize(): Observable<number> {
    return of(100);
  }

  public saveProjectAttachment(projectId: string, attachment: Attachment): Observable<any> {
    return of(0);
  }

  public removeProjectAttachment(projectId: string, fileId: string): Observable<boolean> {
    return of(true);
  }

  public getProjectDocumentTypes(): Observable<string[]> {
    return of(['']);
  }
}
