import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ReceiptDueoutsComponent } from './receipt-dueouts.component';
import {LoggerService} from '@lc-logger-service';
import {ReceiptDetailService} from '../services/receipt-detail-service';
import {ReceiptDetailApiService} from '../services/receipt-detail-api.service';
import {ReceiptDetailServiceMock} from '../services/receipt-detail.service.mock';
import {ReceiptDetailApiServiceMock} from '../services/receipt-detail-api.service.mock';
import {PipesModule} from '../../../../pipes/pipes.module';
import {DmlesDatePipe} from '../../../../pipes/dmles-date.pipe';
import {LocationService} from '../../../inventory/services/location.service';
import {LocationServiceMock} from '../../../inventory/services/location.service.mock';

describe('ReceiptDueoutsComponent', () => {
  let component: ReceiptDueoutsComponent;
  let fixture: ComponentFixture<ReceiptDueoutsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [
        PipesModule.forRoot()
      ],
      declarations: [ ReceiptDueoutsComponent ],
      providers: [LoggerService, DmlesDatePipe,
        {provide: LocationService, useClass: LocationServiceMock},
        {provide: ReceiptDetailService, useClass: ReceiptDetailServiceMock},
        {provide: ReceiptDetailApiService, useClass: ReceiptDetailApiServiceMock}
      ]
    })
    .compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(ReceiptDueoutsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
