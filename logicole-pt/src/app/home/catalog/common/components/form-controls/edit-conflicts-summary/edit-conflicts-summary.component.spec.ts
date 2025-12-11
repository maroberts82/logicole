import {CurrencyPipe} from '@angular/common';
import {HttpClientTestingModule} from '@angular/common/http/testing';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {FormsModule, NgForm} from '@angular/forms';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {AuthenticationService, LoggerService, NotificationService, ProfileApiService} from '@lc-services/*';
import {LcSelectInputComponent} from 'app/common-components/form-inputs/lc-select-input/lc-select-input.component';
import {LcTextAreaInputComponent} from 'app/common-components/form-inputs/lc-text-area-input/lc-text-area-input.component';
import {LcTextInputComponent} from 'app/common-components/form-inputs/lc-text-input/lc-text-input.component';
import {LcTypeaheadComponent} from 'app/common-components/form-other/lc-typeahead/lc-typeahead.component';
import {LcExpandCollapseComponent} from 'app/common-components/lc-expand-collapse/lc-expand-collapse.component';
import {NgxBootstrapModule} from 'app/common-components/ngx-bootstrap/ngx-bootstrap.module';
import {Item} from 'app/home/catalog/models/item.model';
import {FileUploadListComponent} from 'app/home/jmlfdc-admin/abi-management/components/file-upload-list/file-upload-list.component';
import {ProductIdentifierListComponent} from 'app/home/jmlfdc-admin/abi-management/components/product-identifier-list/product-identifier-list.component';
import {AbiRecordNavigationService} from 'app/home/jmlfdc-admin/abi-management/services/abi-record-navigation.service';
import {AbiTypeaheadApiService} from 'app/home/jmlfdc-admin/abi-management/services/abi-typeahead-api.service';
import {AbiTypeaheadServiceMock} from 'app/home/jmlfdc-admin/abi-management/services/abi-typeahead.service.mock';
import {EhrInternalApiServiceMock} from 'app/home/jmlfdc-admin/ehr/services/ehr-internal-api-service.mock';
import {EhrInternalApiService} from 'app/home/jmlfdc-admin/ehr/services/ehr-internal-api.service';
import {PipesModule} from 'app/pipes/pipes.module';
import {AuthenticationServiceMock} from 'app/services/core/authentication.service.mock';
import {NotificationServiceMock} from 'app/services/core/notification.service.mock';
import {ProfileApiServiceMock} from 'app/services/core/profile-api.service.mock';
import {LoaderService} from 'app/services/loader.service';
import {UtilService} from 'app/services/util.service';

import {EditConflictsSummaryComponent} from './edit-conflicts-summary.component';
import {UtilServiceMock} from '../../../../../../services/util.service.mock';
import {DropDownListsApiService} from '../../../../services/drop-down-lists-api/drop-down-lists-api.service';
import {DropDownListsApiServiceMock} from '../../../../services/drop-down-lists-api/drop-down-lists-api.service.mock';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {PermissionService} from '../../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../../services/permission.service.mock';
import {ProductIdentifierListBuilderComponent} from '../../form-inputs/product-identifier-list-builder/product-identifier-list-builder.component';
import {ItemUpdateService} from '../../../../item-management/services/item-update.service';
import {ConflictDetail} from '../../../../item-management/models/conflict-detail.model';

describe('EditConflictsSummaryComponent', () => {
  let component: EditConflictsSummaryComponent;
  let fixture: ComponentFixture<EditConflictsSummaryComponent>;
  let logger: LoggerService;


  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        HttpClientTestingModule,
        FormsModule,
        PipesModule.forRoot(),
        NgxBootstrapModule.forRoot(),
        BrowserAnimationsModule
      ],
      declarations: [
        EditConflictsSummaryComponent,
      ],
      providers: [
        NgForm,
        LoggerService,
        LoaderService,
        UtilService,
        CurrencyPipe,
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(EditConflictsSummaryComponent);
    component = fixture.componentInstance;
    component.conflictDetails = new Array<ConflictDetail>();
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  // TODO: Uncomment this when the manufacturer typeahead control is replaced
  // it('should have no a11y violations', waitForAsync(() => {
  //   a11yTests(fixture.nativeElement)
  //     .then((results) => {
  //       expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
  //     })
  //     .catch((error) => {
  //       logger.error(`${error}`);
  //     });
  // }));
});
