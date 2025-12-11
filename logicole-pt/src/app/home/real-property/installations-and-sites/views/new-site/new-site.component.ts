import { Component, OnInit, ViewChild } from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {RouteConstants} from '@lc-constants/*';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {LcSiteDetailsComponent} from '../../components/site-details/lc-site-details.component';

@Component({
  selector: 'new-site',
  templateUrl: './new-site.component.html',
  styles: []
})
export class NewSiteComponent implements OnInit {

  @ViewChild('newSiteDetails', { static: true })
  public newSiteDetailsComponent: LcSiteDetailsComponent;

  constructor(private logger: LoggerService, private navigationService: StateNavigationService) { }

  public ngOnInit() {
  }


  public cancelCreateSite() {
    this.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_SITES);
  }

  public createSite() {
    if (this.newSiteDetailsComponent) {
      this.newSiteDetailsComponent.createSite();
    }
  }
}
