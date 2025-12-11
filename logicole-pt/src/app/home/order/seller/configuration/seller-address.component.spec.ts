import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';

import {ToastrModule} from 'ngx-toastr';
import {HttpTestModule} from '@lc-test-modules';
import {FormsModule} from '@angular/forms';
import {LoggerService} from '@lc-logger-service';
import {SellerService} from '../services/seller.service';
import {SellerApiService} from '../services/seller-api.service';
import {SellerAddressComponent} from './seller-address.component';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {PipesModule} from '../../../../pipes/pipes.module';
import {FilterOnPipe} from '../../../../pipes/filter-on.pipe';
import {LoginService, NotificationService, ProfileApiService} from '@lc-services/*';
import {LoginServiceMock} from '../../../../services/core/login.service.mock';
import {CommonComponentsModule} from '@lc-common-components';
import {PermissionService} from '../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../services/permission.service.mock';

describe('SellerAddressComponent', () => {
  let component: SellerAddressComponent;
  let fixture: ComponentFixture<SellerAddressComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [ FormsModule,
        PipesModule,
        CommonComponentsModule,
        HttpTestModule.forRoot(),
        ToastrModule.forRoot()],
      declarations: [SellerAddressComponent],
      providers: [LoggerService, SellerService, SellerApiService,
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        NotificationService, FilterOnPipe, ProfileApiService],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    })
      .compileComponents();
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(SellerAddressComponent);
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
