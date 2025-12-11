import {CUSTOM_ELEMENTS_SCHEMA, Input} from '@angular/core';
import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {FormsModule, NgForm} from '@angular/forms';
import {LoggerService} from '@lc-logger-service';
import {HttpClientTestingModule} from '@angular/common/http/testing';
import {PipesModule} from '../../../../../../../pipes/pipes.module';
import {NgxBootstrapModule} from '../../../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {PackagingDetailsTableComponent} from './packaging-details-table.component';
import {UtilService} from '../../../../../../../services/util.service';
import {PackagingLabelsService} from '../../../../../services/packaging-labels/packaging-labels.service';
import {UtilServiceMock} from '../../../../../../../services/util.service.mock';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {Item} from '../../../../../models/item.model';
import {PermissionService} from '../../../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../../../services/permission.service.mock';
import {PackagingDetail} from '../../../../../models/packaging-detail.model';
import {CatalogPermissionsUtilityService} from '../../../../../services/catalog-permissions-utility/catalog-permissions-utility.service';
import {CatalogPermissionsUtilityServiceMock} from '../../../../../services/catalog-permissions-utility/catalog-permissions-utility.service.mock';

describe('PackagingDetailsTableComponent', () => {
  let component: PackagingDetailsTableComponent;
  let fixture: ComponentFixture<PackagingDetailsTableComponent>;
  let logger: LoggerService;

  function getElementById(id){
    return fixture.debugElement.nativeElement.querySelector(`#${id}`);
  }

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
        PackagingDetailsTableComponent,
      ],
      providers: [
        NgForm,
        LoggerService,
        PackagingLabelsService,
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: CatalogPermissionsUtilityService, useClass: CatalogPermissionsUtilityServiceMock },
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(PackagingDetailsTableComponent);
    component = fixture.componentInstance;
    component.displayMode = 'edit';
    component.item = new Item();
    component.item.packaging = new Array<PackagingDetail>();
    component.item.packaging[0] = new PackagingDetail();
    component.item.packaging[0].packageQuantity = 5;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should have no a11y violations', waitForAsync(() => {
    a11yTests(fixture.nativeElement)
      .then((results) => {
        expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
      })
      .catch((error) => {
        logger.error(`${error}`);
      });
  }));
});
