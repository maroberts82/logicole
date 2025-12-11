import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {NavigationTestModule} from '@lc-test-modules';
import {LoggerService, NotificationService} from '@lc-services/*';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {ToastrService} from 'ngx-toastr';
import {SidePanelService} from '../../../../services/side-panel.service';
import {InventoryService} from '../../services/inventory.service';
import {InventoryServiceMock} from '../../services/inventory.service.mock';
import {InventoryApiService} from '../../services/inventory-api.service';
import {InventoryApiServiceMock} from '../../services/inventory-api.service.mock';
import {SearchUtilityService} from '../../../../services/search-utility.service';
import {SearchUtilityServiceMock} from '../../../../services/search-utility.service.mock';
import {UtilService} from '../../../../services/util.service';
import {PermissionService} from '../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../services/permission.service.mock';
import {NotificationServiceMock} from '../../../../services/core/notification.service.mock';
import {CurrencyPipe} from '@angular/common';
import {InvRecDetailsAttachmentsComponent} from './inv-rec-details-attachments.component';

describe('InvRecDetailsAttachmentsComponent', () => {
  let component: InvRecDetailsAttachmentsComponent;
  let fixture: ComponentFixture<InvRecDetailsAttachmentsComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [NavigationTestModule.forRoot()],
      declarations: [InvRecDetailsAttachmentsComponent],
      providers: [LoggerService, UtilService, CurrencyPipe,
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: InventoryService, useClass: InventoryServiceMock},
        {provide: InventoryApiService, useClass: InventoryApiServiceMock}
      ]
    })
      .compileComponents();

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(InvRecDetailsAttachmentsComponent);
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
