import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {InvLocationFinderComponent} from './inv-location-finder.component';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-logger-service';
import {InventoryService} from '../../services/inventory.service';
import {HttpTestModule} from '@lc-test-modules';
import {NgxBootstrapModule} from '../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../pipes/pipes.module';
import {UtilService} from '../../../../services/util.service';
import {InventoryApiService} from '../../services/inventory-api.service';
import {InventoryApiServiceMock} from '../../services/inventory-api.service.mock';
import {CurrencyPipe} from '@angular/common';
import {NotificationService} from '@lc-services/*';
import {ToastrModule} from 'ngx-toastr';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {InventoryServiceMock} from '../../services/inventory.service.mock';

describe('InvLocationFinderComponent', () => {
  let component: InvLocationFinderComponent;
  let fixture: ComponentFixture<InvLocationFinderComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        HttpTestModule,
        BrowserAnimationsModule,
        FormsModule,
        PipesModule.forRoot(),
        ToastrModule.forRoot(),
        NgxBootstrapModule.forRoot()],
      declarations: [InvLocationFinderComponent],
      providers: [
        {provide: InventoryService, useClass: InventoryServiceMock},
        {provide: InventoryApiService, useClass: InventoryApiServiceMock},
        LoggerService,
        CurrencyPipe,
        NotificationService,
        UtilService]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(InvLocationFinderComponent);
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
          logger.error(`${error}`);
        });
    }));
  });

});
