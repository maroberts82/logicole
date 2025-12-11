import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';

import {ToastrModule} from 'ngx-toastr';
import {HttpTestModule} from '@lc-test-modules';
import {FormsModule} from '@angular/forms';
import {LoggerService} from '@lc-logger-service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {SellerService} from '../services/seller.service';
import {SellerApiService} from '../services/seller-api.service';
import {SellerAssociatedBuyerAccountComponent} from './seller-associated-buyer-account.component';
import {LoginService, NotificationService, ProfileApiService} from '@lc-services/*';
import {LoginServiceMock} from '../../../../services/core/login.service.mock';
import {PermissionService} from '../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../services/permission.service.mock';

describe('SellerAssociatedBuyerAccountComponent', () => {
    let component: SellerAssociatedBuyerAccountComponent;
    let fixture: ComponentFixture<SellerAssociatedBuyerAccountComponent>;
    let loggerService: LoggerService;

    beforeEach(waitForAsync(() => {
        TestBed.configureTestingModule({
          imports: [FormsModule, HttpTestModule.forRoot(), ToastrModule.forRoot()],
          declarations: [SellerAssociatedBuyerAccountComponent],
          providers: [LoggerService, LoginService, SellerService, SellerApiService, NotificationService, ProfileApiService,
            {provide: LoginService, useClass: LoginServiceMock},
            {provide: PermissionService, useClass: PermissionServiceMock},
          ],
          schemas: [CUSTOM_ELEMENTS_SCHEMA]
        })
          .compileComponents();
      loggerService = TestBed.inject(LoggerService);
    }));

    beforeEach(() => {
        fixture = TestBed.createComponent(SellerAssociatedBuyerAccountComponent);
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
