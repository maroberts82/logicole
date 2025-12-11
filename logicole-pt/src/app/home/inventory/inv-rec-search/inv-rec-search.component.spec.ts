import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {InvRecSearchComponent} from './inv-rec-search.component';
import {CommonComponentsModule} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../pipes/pipes.module';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {SidePanelService} from '../../../services/side-panel.service';
import {InventoryService} from '../services/inventory.service';
import {ToastrModule, ToastrService} from 'ngx-toastr';
import {LoggerService} from '@lc-services/*';
import {InventoryApiService} from '../services/inventory-api.service';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {InventoryServiceMock} from '../services/inventory.service.mock';
import {InventoryApiServiceMock} from '../services/inventory-api.service.mock';
import {runA11yTests} from '../../../spec-helper/a11y-tests.spec';
import {InventorySystem} from '../models/inv-system.model';
import {SearchUtilityService} from '../../../services/search-utility.service';
import {SearchUtilityServiceMock} from '../../../services/search-utility.service.mock';

describe('InvRecSearchComponent', () => {
  let component: InvRecSearchComponent;
  let fixture: ComponentFixture<InvRecSearchComponent>;
  let logger: LoggerService;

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
      declarations: [InvRecSearchComponent],
      providers: [
        LoggerService,
        ToastrService,
        SidePanelService,
        {provide: InventoryService, useClass: InventoryServiceMock},
        {provide: InventoryApiService, useClass: InventoryApiServiceMock},
        {provide: SearchUtilityService, useClass: SearchUtilityServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(InvRecSearchComponent);
    component = fixture.componentInstance;
    component.selectedInventoryOwnerOnInventorySearchView = new InventorySystem();
    component.inventoryOwners = [];
    component.inventoryOwners.push(new InventorySystem());
    component.getInventoryRecords = function() {

    };
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      runA11yTests(fixture.nativeElement, logger);
    }));
  });

});
