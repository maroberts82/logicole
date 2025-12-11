import {Component, Input, OnChanges, OnDestroy, OnInit, SimpleChanges} from '@angular/core';
import {ControlContainer, NgForm} from '@angular/forms';
import {Item} from 'app/home/catalog/models/item.model';
import {ElementConstants, OrganizationConstants} from '@lc-constants/*';
import {takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {LoginService, NotificationService} from '@lc-services/*';


@Component({
  selector: 'lc-catalog-management-uploads',
  templateUrl: './catalog-management-uploads.component.html',
  viewProviders: [{provide: ControlContainer, useExisting: NgForm}]
})
export class CatalogManagementUploadsComponent implements OnInit {
  constructor(
  ) {
  }

  public ngOnInit() {
  }
}
