import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {EnterpriseSourcingForItemPaneComponent} from './enterprise-sourcing-for-item-pane.component';
import {LoggerService} from '@lc-logger-service';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {ToastrModule} from 'ngx-toastr';
import {PaginationModule} from 'ngx-bootstrap/pagination';
import {SearchUtilityService} from '../../../../../services/search-utility.service';
import {SearchUtilityServiceMock} from '../../../../../services/search-utility.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA} from '@angular/core';
import {ItemService} from '../../services/item.service';
import {EnterpriseSourcingService} from '../../../enterprise-sourcing-management/services/enterprise-sourcing.service';
import {AbiUtilityApiService} from '../../../../jmlfdc-admin/abi-management/services/abi-utility-api.service';
import {PermissionService} from '../../../../../services/permission.service';
import {NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../../services/util.service';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {LcElementCheckerDirective} from '../../../../../directives/lc-element-checker.directive';
import {AbiStagingManagementApiService} from '../../../../jmlfdc-admin/abi-management/services/abi-staging-management-api.service';
import {AbiStagingManagementApiServiceMock} from '../../../../jmlfdc-admin/abi-management/services/abi-staging-management-api.service.mock';
import {SellerService} from 'app/home/order/seller/services/seller.service';
import {DropDownListsApiService} from '../../../services/drop-down-lists-api/drop-down-lists-api.service';
import {DropDownListsApiServiceMock} from '../../../services/drop-down-lists-api/drop-down-lists-api.service.mock';

describe('EnterpriseSourcingForItemPaneComponent', () => {
  let component: EnterpriseSourcingForItemPaneComponent;
  let fixture: ComponentFixture<EnterpriseSourcingForItemPaneComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [FormsModule, PipesModule.forRoot(), HttpTestModule.forRoot(), NavigationTestModule.forRoot(),
        ToastrModule.forRoot(), PaginationModule.forRoot() ],
      declarations: [ EnterpriseSourcingForItemPaneComponent,
        LcElementCheckerDirective
      ],
      providers: [
        {provide: SearchUtilityService, useClass: SearchUtilityServiceMock},
        ItemService,
        EnterpriseSourcingService,
        AbiUtilityApiService,
        {provide: AbiStagingManagementApiService, useClass: AbiStagingManagementApiServiceMock},
        {provide: DropDownListsApiService, useClass: DropDownListsApiServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        LoggerService,
        SellerService
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA]
    })
      .compileComponents();
    loggerService = TestBed.inject(LoggerService);
  }), 100000);

  beforeEach(() => {
    fixture = TestBed.createComponent(EnterpriseSourcingForItemPaneComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
