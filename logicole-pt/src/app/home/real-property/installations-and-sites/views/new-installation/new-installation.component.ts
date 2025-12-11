import { Component, OnInit } from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {InstallationSiteService} from '../../../services/installation-site.service';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {RouteConstants} from '@lc-constants/*';

@Component({
  selector: 'new-installation',
  templateUrl: './new-installation.component.html',
  styles: []
})
export class NewInstallationComponent implements OnInit {

  public isNewInstallation: boolean = true;

  constructor(private logger: LoggerService) { }

  public ngOnInit() {
  }

  public getBackRoute() {
    return RouteConstants.REAL_PROPERTY_INSTALLATIONS;
  }
}
