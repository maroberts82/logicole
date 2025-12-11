import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {LcTreeComponent} from './lc-tree.component';
import {LoggerService} from '@lc-logger-service';
import {DmlesSimpleTreeService} from '@lc-common-components';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {FormsModule} from '@angular/forms';
import {HttpTestModule} from '@lc-test-modules';
import {TreeModule} from '@circlon/angular-tree-component';

describe('LcTreeComponent', () => {
  let component: LcTreeComponent<any>;
  let fixture: ComponentFixture<LcTreeComponent<any>>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [FormsModule, HttpTestModule.forRoot(), TreeModule],
      declarations: [LcTreeComponent],
      providers: [LoggerService, DmlesSimpleTreeService],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcTreeComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
