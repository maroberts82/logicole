import {Injectable} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {Observable} from 'rxjs';
import {AuthenticationService, LoggerService} from '@lc-services/*';
import {LoaderService} from '../../../../services/loader.service';
import {ApiService} from '../../../../services/api.service';
import {ApiConstants} from '@lc-constants/*';
import {SlepProject} from '../../models/slep-project';
import {SlepLot} from '../../models/slep-lot';
import {SlepSearchCriterion} from '../../models/slep-search-criterion';
import {Attachment} from '@lc-app-models';

@Injectable()
export class ProjectManagementApiService extends ApiService {

  private serviceName: string = 'ProjectManagementApiService';

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.SLEP_API, logger, http, authenticationService, loaderService);

    this.logger.debug(`${this.serviceName} - Start`);
  }

  public getProjectList(includeAction: boolean): Observable<SlepProject[]> {
    // Sort so that new projects with project status of 'Initiated' appear first
    const sortFields: any = [
      {
        'propName': 'status',
        'sorting': 'desc'
      },
      {
        'propName': 'startDate',
        'sorting': 'desc'
      }
    ];

    const filter: any = {
      'sortFields': sortFields
    };

    return this.post(`project/getProjectList?includeAction=` + includeAction, filter);
  }

  public getProjectDetails(projectId: string, retrieveOnlyLotsReadyToBeVerified: boolean): Observable<SlepProject> {
    let filter: any;
    const searchCriteria: SlepSearchCriterion[] = [];

    if (retrieveOnlyLotsReadyToBeVerified) {
      // Retrieve lots that have fdaDecision but do not have verifiedDate, and do not have a New Lot Status of TESTING
      searchCriteria.push({
          'propName': 'verifiedDate',
          'propValues': [null],
          'method': 'in'
        },
        {
          'propName': 'fdaDecision',
          'propValues': [null],
          'method': 'in',
          'include': false,
        },
        {
          'propName': 'fdaStatus',
          'propValues': ['TESTING'],
          'method': 'in',
          'include': false,
        });

      filter = {
        'searchCriteria': searchCriteria
      };
    } else {
      filter = {};
    }

    return this.post(`project/getProjectDetails?projectId=` + encodeURIComponent(projectId), filter);
  }

  public getAddableLotNumbers(): Observable<SlepLot[]> {
    return this.post(`project/getAddableLotNumbers`, {});
  }

  public addProject(project: any): Observable<Response> {
    return this.post(`project/addProject`, project);
  }

  public editProject(project: any): Observable<Response> {
    return this.post(`project/editProject`, project);
  }

  public verifyProject(project: any): Observable<Response> {
    return this.post(`project/verifyProject`, project);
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
      if (!data[i].isNew) {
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
    }

    return result;
  }

  public getMaxUploadSize(): Observable<number> {
    return this.get('project/getMaxUploadSize');
  }

  public saveProjectAttachment(projectId: string, attachment: Attachment): Observable<Attachment> {
    return this.post(`project/saveProjectAttachment?projectId=${projectId}`, attachment);
  }

  public removeProjectAttachment(projectId: string, fileId: string): Observable<boolean> {
    return this.get(`project/removeProjectAttachment?projectId=${projectId}&fileId=${fileId}`);
  }

  public getProjectDocumentTypes(): Observable<string[]> {
    return this.get('project/getProjectDocumentTypes');
  }

}
