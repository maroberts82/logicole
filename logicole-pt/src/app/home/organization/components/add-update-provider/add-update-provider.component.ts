import { Component, OnInit, ViewChild } from '@angular/core';
import {ProviderService} from '../../../../services/provider.service';
import { Subject } from 'rxjs';
import {Provider} from '../../../../models/provider.model';
import { takeUntil } from 'rxjs/operators';
import { NgForm } from '@angular/forms';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {RouteConstants} from '@lc-constants/*';
import {UtilService} from '../../../../services/util.service';
import {ProviderType} from '../../../../models/provider-type.model';

@Component({
  selector: 'lc-add-update-provider',
  templateUrl: './add-update-provider.component.html'
})
export class AddUpdateProviderComponent implements OnInit {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public provider: Provider;

  public providerTypes: Array<ProviderType> = new Array<ProviderType>();
  public nextParameter: string;

  public updateParameter: string;

  public title: string = 'Add Provider';

  public editRowIndex: number = -1;

  private maxEditRow: number = -1;

  @ViewChild('addUpdateProviderForm', {static: true}) public addUpdateProviderForm: NgForm;

  constructor(private providerService: ProviderService,
              private notificationService: NotificationService,
              private stateNavigationService: StateNavigationService,
              private utilService: UtilService) { }

  public ngOnInit() {
    this.provider = this.providerService.selectedProvider;
    this.setTitle();
    this.setMaxEditRowIndex();
    this.setProviderTypes();
  }


  public cancelAddEditProvider() {
    this.stateNavigationService.navigateToState(RouteConstants.PROVIDER_MANAGEMENT).then(t => {
      this.providerService.selectedProvider = null;
    });

  }

  public saveProvider() {
    if (this.addUpdateProviderForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.addUpdateProviderForm));
    } else {
      this.providerService.saveProvider(this.provider).pipe(takeUntil(this.destroy$)).subscribe(t => {
        this.stateNavigationService.navigateToState(RouteConstants.PROVIDER_MANAGEMENT, true);
      });
    }
  }

  public addParameter() {
    if (this.provider) {
      if (!this.provider.parameters) {
        this.provider.parameters = [];
      }
      if (this.nextParameter && this.nextParameter.length > 0) {
        this.provider.parameters.push(this.nextParameter);
        this.nextParameter = null;
        this.setMaxEditRowIndex();
      } else {
        // throw error
        this.notificationService.errorMsg('Parameters cannot be empty', 'Invalid Parameter');
      }
    }
  }

  public deleteParameter(parameter: string) {
    if (this.provider && this.provider.parameters.length > 0) {
      const foundIndex = this.provider.parameters.findIndex((t) => t === parameter);
      if (foundIndex >= 0) {
        this.provider.parameters.splice(foundIndex, 1);
      }
    }
  }

  public isEditingThisRow(param: string, index: number) {
    return this.editRowIndex === index;
  }

  public closeRowEdit() {
    this.updateParameter = null;
    this.editRowIndex = -1;
  }

  public saveRowEdit() {
    if (this.provider && this.provider.parameters && this.updateParameter) {
      this.provider.parameters[this.editRowIndex] = this.updateParameter;
      this.updateParameter = null;
      this.editRowIndex = -1;
    } else {
      this.updateParameter = null;
      this.editRowIndex = -1;
    }
  }

  public editRow(parameter, i) {
    this.updateParameter = parameter;
    this.editRowIndex = i;
  }

  public isEditingAnyRow() {
    return this.editRowIndex >= 0;
  }

  private setMaxEditRowIndex() {
    if (this.provider && this.provider.parameters) {
      this.maxEditRow = this.provider.parameters.length - 1;
    } else {
      this.maxEditRow = -1;
    }
  }

  private setTitle() {
    if (this.provider && this.provider.name && this.provider.name.length > 0) {
      this.title = 'Update Provider';
    }
  }

  private setProviderTypes() {
    this.providerService.getProviderTypes().pipe(takeUntil(this.destroy$)).subscribe(t => {
      this.providerTypes = t;
    });
  }



}
