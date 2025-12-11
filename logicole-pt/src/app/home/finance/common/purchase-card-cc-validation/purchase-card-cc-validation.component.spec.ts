import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {PurchaseCardCcValidationComponent} from './purchase-card-cc-validation.component';
import {LoggerService} from '@lc-logger-service';
import {PipesModule} from '../../../../pipes/pipes.module';
import {CommonComponentsModule} from '@lc-common-components';
import {FormsModule, NgForm} from '@angular/forms';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {PermissionService} from '../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../services/permission.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {runA11yTests} from '../../../../spec-helper/a11y-tests.spec';
import {PurchaseCardApiService} from '../../services/purchase-card-api.service';
import {PurchaseCardApiServiceMock} from '../../services/puchase-card-api.service.mock';
import {WorkflowService} from '../../../../services/workflow.service';
import {WorkflowServiceMock} from '../../../../services/workflow.service.mock';
import {LcCrossFieldValidatorDirective} from '../../../../directives/lc-cross-field-validator.directive';
import {PurchaseCard} from '../../models/purchase-card.model';

describe('PurchaseCardCcValidationComponent', () => {
  let component: PurchaseCardCcValidationComponent;
  let fixture: ComponentFixture<PurchaseCardCcValidationComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        PipesModule.forRoot(),
        CommonComponentsModule.forRoot(),
        FormsModule,
        BrowserAnimationsModule,

      ],
      declarations: [
        PurchaseCardCcValidationComponent,
        LcCrossFieldValidatorDirective,
      ],
      providers: [
        NgForm,
        {provide: WorkflowService, useClass: WorkflowServiceMock},
        {provide: PurchaseCardApiService, useClass: PurchaseCardApiServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(PurchaseCardCcValidationComponent);
    loggerService = TestBed.inject(LoggerService);
    component = fixture.componentInstance;
    component.purchaseCard = { cardNumber: '123' } as PurchaseCard;
    fixture.detectChanges();
  });

  afterEach(() => {
    loggerService = null;
    component = null;
    fixture = null;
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


