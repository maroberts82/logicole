import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {LcRecurrenceInputComponent} from './lc-recurrence-input.component';
import {UtilService} from '../../../services/util.service';
import {LcSwitchComponent} from '../../lc-switch/lc-switch.component';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {FormsModule} from '@angular/forms';
import {CurrencyPipe} from '@angular/common';

describe('LcRecurrenceInputComponent', () => {
  let component: LcRecurrenceInputComponent;
  let fixture: ComponentFixture<LcRecurrenceInputComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [FormsModule],
      declarations: [ LcRecurrenceInputComponent, LcSwitchComponent ],
      providers: [UtilService, CurrencyPipe],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcRecurrenceInputComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
