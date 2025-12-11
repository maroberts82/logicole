import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {FormsModule, NgForm} from '@angular/forms';
import {LoggerService} from '@lc-logger-service';
import {HttpClientTestingModule} from '@angular/common/http/testing';
import {PipesModule} from '../../../../../../../pipes/pipes.module';
import {NgxBootstrapModule} from '../../../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {PackagingDetailsRowComponent} from './packaging-details-row.component';
import {UtilService} from '../../../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../../../services/util.service.mock';
import {PackagingLabelsService} from '../../../../../services/packaging-labels/packaging-labels.service';
import {AbiUtilityApiService} from '../../../../../../jmlfdc-admin/abi-management/services/abi-utility-api.service';
import {AbiUtilityApiServiceMock} from '../../../../../../jmlfdc-admin/abi-management/services/abi-utility-api.service.mock';
import {DropDownListsApiService} from '../../../../../services/drop-down-lists-api/drop-down-lists-api.service';
import {DropDownListsApiServiceMock} from '../../../../../services/drop-down-lists-api/drop-down-lists-api.service.mock';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {Item} from '../../../../../models/item.model';
import {LoaderService} from '../../../../../../../services/loader.service';
import {CommonComponentsModule} from '@lc-common-components';
import {ItemService} from '../../../../../item-management/services/item.service';
import {ItemServiceMock} from '../../../../../item-management/services/item.service.mock';
import {NotificationServiceMock} from '../../../../../../../services/core/notification.service.mock';
import {NotificationService} from '@lc-services/*';
import {CatalogService} from '../../../../../catalog-management/services/catalog.service';
import {CatalogServiceMock} from '../../../../../catalog-management/services/catalog-service.mock';
import {PermissionServiceMock} from '../../../../../../../services/permission.service.mock';
import {PermissionService} from '../../../../../../../services/permission.service';
import {PackagingDetail} from '../../../../../models/packaging-detail.model';
import {CatalogPermissionsUtilityService} from '../../../../../services/catalog-permissions-utility/catalog-permissions-utility.service';
import {CatalogPermissionsUtilityServiceMock} from '../../../../../services/catalog-permissions-utility/catalog-permissions-utility.service.mock';

describe('PackagingDetailsRowComponent', () => {
  let component: PackagingDetailsRowComponent;
  let fixture: ComponentFixture<PackagingDetailsRowComponent>;
  let logger: LoggerService;

  function getElementById(id){
    return fixture.debugElement.nativeElement.querySelector(`#${id}`);
  }

  function itemData() {
    component.item.packaging = new Array<PackagingDetail>();
    component.item.packaging.push(new PackagingDetail());
    component.item.packaging.push(new PackagingDetail());
    component.item.packaging.push(new PackagingDetail());
    component.item.packaging[0].enterprisePackageIdentifier = 'foo';
    fixture.detectChanges();
  }

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        HttpClientTestingModule,
        BrowserAnimationsModule,
        CommonComponentsModule.forRoot(),
        FormsModule,
        PipesModule.forRoot(),
        NgxBootstrapModule.forRoot(),
        BrowserAnimationsModule
      ],
      declarations: [
        PackagingDetailsRowComponent,
      ],
      providers: [
        NgForm,
        LoggerService,
        LoaderService,
        { provide: CatalogService, useClass: CatalogServiceMock },
        { provide: UtilService, useClass: UtilServiceMock },
        { provide: AbiUtilityApiService, useClass: AbiUtilityApiServiceMock },
        { provide: ItemService, useClass: ItemServiceMock },
        { provide: DropDownListsApiService, useClass: DropDownListsApiServiceMock },
        PackagingLabelsService,
        { provide: NotificationService, useClass: NotificationServiceMock },
        { provide: CatalogPermissionsUtilityService, useClass: CatalogPermissionsUtilityServiceMock },
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(PackagingDetailsRowComponent);
    component = fixture.componentInstance;
    component.item = new Item();
    component.packagingDetailRowIndex = 0;
    component.displayMode = 'edit';
    component.isReadOnly = false;

    fixture.detectChanges();
  });

  it('should create', () => {
    itemData();
    expect(component).toBeTruthy();
  });

  it('should have no a11y violations', waitForAsync(() => {
    itemData();
    a11yTests(fixture.nativeElement)
      .then((results) => {
        expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
      })
      .catch((error) => {
        logger.error(`${error}`);
      });
  }));
});
