import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {InvRecDetailsComponent} from './inv-rec-details.component';
import {InventoryService} from '../../services/inventory.service';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {LoggerService} from '@lc-services/*';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {InventoryApiService} from '../../services/inventory-api.service';
import {ToastrModule, ToastrService} from 'ngx-toastr';
import {PipesModule} from '../../../../pipes/pipes.module';
import {InventoryServiceMock} from '../../services/inventory.service.mock';
import {InventoryApiServiceMock} from '../../services/inventory-api.service.mock';
import {CommonComponentsModule} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';

describe('InvRecDetailsComponent', () => {
  let component: InvRecDetailsComponent;
  let fixture: ComponentFixture<InvRecDetailsComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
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
      declarations: [InvRecDetailsComponent],
      providers: [
        LoggerService,
        ToastrService,
        {provide: InventoryService, useClass: InventoryServiceMock},
        {provide: InventoryApiService, useClass: InventoryApiServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    })
      .compileComponents();

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(InvRecDetailsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      const options: any = {rules: {'label': {enabled: false}}};

      a11yTests(fixture.nativeElement, options)
        .then((results) => {
          expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
        })
        .catch((error) => {
          logger.error(`${error}`);
        });
    }));
  });

});
