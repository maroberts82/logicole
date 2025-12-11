import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import { InvReplenishmentComponent } from './inv-replenishment.component';
import {LoggerService} from '@lc-logger-service';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {ToastrModule, ToastrService} from 'ngx-toastr';
import {CommonComponentsModule} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {PipesModule} from '../../../pipes/pipes.module';
import {SidePanelService} from '../../../services/side-panel.service';
import {InventoryService} from '../services/inventory.service';
import {InventoryServiceMock} from '../services/inventory.service.mock';
import {InventoryApiService} from '../services/inventory-api.service';
import {InventoryApiServiceMock} from '../services/inventory-api.service.mock';
import {SearchUtilityService} from '../../../services/search-utility.service';
import {SearchUtilityServiceMock} from '../../../services/search-utility.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {runA11yTests} from '../../../spec-helper/a11y-tests.spec';
import {LoginService} from '@lc-services/*';
import {LoginServiceMock} from '../../../services/core/login.service.mock';

describe('InvReplenishmentComponent', () => {
  let component: InvReplenishmentComponent;
  let fixture: ComponentFixture<InvReplenishmentComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    const parent: any = {fqn: 'blah'};
    TestBed.configureTestingModule({
      imports: [
        HttpTestModule.forRoot(),
        NavigationTestModule.forRoot(),
        ToastrModule.forRoot(),
        CommonComponentsModule,
        FormsModule,
        BrowserAnimationsModule,
        PipesModule,
      ],
      declarations: [InvReplenishmentComponent],
      providers: [
        LoggerService,
        ToastrService,
        SidePanelService,
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: InventoryService, useClass: InventoryServiceMock},
        {provide: InventoryApiService, useClass: InventoryApiServiceMock},
        {provide: SearchUtilityService, useClass: SearchUtilityServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(InvReplenishmentComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      runA11yTests(fixture.nativeElement, loggerService);
    }));
  });

});
