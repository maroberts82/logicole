import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {TargetCurrencyInputComponent} from './target-currency-input.component';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../pipes/pipes.module';
import {CommonModule, CurrencyPipe} from '@angular/common';
import {CommonComponentsModule} from '@lc-common-components';
import {LoggerService} from '@lc-services/*';
import {UtilService} from '../../../../services/util.service';

describe('TargetCurrencyInputComponent', () => {
  let component: TargetCurrencyInputComponent;
  let fixture: ComponentFixture<TargetCurrencyInputComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [CommonModule, CommonComponentsModule, FormsModule, PipesModule],
      declarations: [TargetCurrencyInputComponent],
      providers: [CurrencyPipe, LoggerService, UtilService]
    })
      .compileComponents();
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(TargetCurrencyInputComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
