import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {CatalogContentComponent} from './catalog-content.component';
import {LoggerService} from '@lc-logger-service';
import {FormsModule} from '@angular/forms';
import {ServicesModule} from '../../../../../services/services.module';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {RequestService} from '../../services/request.service';
import {RequestApiService} from '../../services/request-api.service';
import {RequestServiceMock} from '../../services/request.service.mock';
import {RequestApiServiceMock} from '../../services/request-api.service.mock';
import {EquipmentRequest} from '../../models/equipment-request.model';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {DmlesTitleCasePipe} from '../../../../../pipes/dmles-title-case.pipe';
import {CatalogItem} from '../../models/catalog-item.model';

describe('CatalogContentComponent', () => {
  let component: CatalogContentComponent;
  let fixture: ComponentFixture<CatalogContentComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        ServicesModule.forRoot(),
        PipesModule.forRoot()
      ],
      declarations: [CatalogContentComponent],
      providers: [
        {provide: RequestService, useClass: RequestServiceMock},
        {provide: RequestApiService, useClass: RequestApiServiceMock},
        DmlesTitleCasePipe
      ]
    });
    logger = TestBed.inject(LoggerService);

    const requestService: RequestService = TestBed.inject(RequestService);
    requestService.request = new EquipmentRequest();
    const catalogItem = new CatalogItem();
    catalogItem.longItemDesc = 'test';
    catalogItem.manufacturerNm = 'test';
    catalogItem.itemId = 'test';
    requestService.request.catalogItem = catalogItem;
  }), 100000);

  beforeEach(() => {
    fixture = TestBed.createComponent(CatalogContentComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should have no a11y violations', waitForAsync(() => {
    a11yTests(fixture.nativeElement)
      .then((results) => {
        // set to expect 1 due to failing on maintenanceRequirementComment{{index}} for missing label, but label is hidden
        expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
      })
      .catch((error) => {
        logger.error(`${error}`);
      });
  }), 10000);
});
