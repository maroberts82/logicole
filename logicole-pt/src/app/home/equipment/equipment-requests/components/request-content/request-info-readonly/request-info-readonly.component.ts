import {Component, OnInit} from '@angular/core';
import {RequestService} from '../../../services/request.service';
import {RequestApiService} from '../../../services/request-api.service';

@Component({
  selector: 'lc-request-info-readonly',
  templateUrl: './request-info-readonly.component.html'
})
export class RequestInfoReadonlyComponent implements OnInit {

  public criticalCodes: any[];

  constructor(public requestService: RequestService,
              private requestApiService: RequestApiService) {
  }

  public ngOnInit(): void {
    this.loadCriticalityCodes();
  }

  private loadCriticalityCodes(): void {
    this.requestApiService.getCriticalCodes().subscribe(requestCriticality => {
      this.criticalCodes = requestCriticality[0].criticalCodes;
    });
  }

}
