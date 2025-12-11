import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {LoggerService} from '@lc-services/*';
import {CommonComponentsModule} from '@lc-common-components';
import {PermissionService} from 'app/services/permission.service';
import {PermissionServiceMock} from 'app/services/permission.service.mock';
import {UtilService} from 'app/services/util.service';
import {UtilServiceMock} from 'app/services/util.service.mock';
import {HttpClientModule} from '@angular/common/http';
import {PipesModule} from 'app/pipes/pipes.module';
import {NavigationTestModule} from '@lc-test-modules';
import {ToastrModule} from 'ngx-toastr';
import {ServicesModule} from 'app/services/services.module';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {ZoneService} from '../../../../services/zone.service';
import {SpaceLookupService} from '../../../../services/space-lookup.service';
import {FacilityZonesEditDetailsComponent} from './facility-zones-edit-details.component';
import {SpaceLookupServiceMock} from '../../../../services/space-lookup.service.mock';
import {ZoneServiceMock} from '../../../../services/zone.service.mock';

describe('FacilityZonesEditDetailsComponent', () => {
  let component: FacilityZonesEditDetailsComponent;
  let fixture: ComponentFixture<FacilityZonesEditDetailsComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule.forRoot(),
        PipesModule.forRoot(),
        HttpClientModule,
        NavigationTestModule.forRoot(),
        ToastrModule.forRoot(),
        ServicesModule.forRoot()
      ],
      declarations: [FacilityZonesEditDetailsComponent],
      providers: [
        LoggerService,
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: SpaceLookupService, useClass: SpaceLookupServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: ZoneService, useClass: ZoneServiceMock}
      ],
      schemas: [
        CUSTOM_ELEMENTS_SCHEMA
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(FacilityZonesEditDetailsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {

      a11yTests(fixture.nativeElement)
        .then((results) => {
          expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
        })
        .catch((error) => {
          loggerService.error(`${error}`);
        });
    }));
  });
});
