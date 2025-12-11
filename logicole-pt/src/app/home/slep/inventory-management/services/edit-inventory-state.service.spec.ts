import {inject, TestBed} from '@angular/core/testing';
import {EditInventoryStateService} from './edit-inventory-state.service';
import {LoggerService} from '@lc-logger-service';

describe('EditInventoryStateService', () => {
  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        EditInventoryStateService,
        LoggerService
      ]
    });
  });

  it('should be created', inject([EditInventoryStateService], (service: EditInventoryStateService) => {
    expect(service).toBeTruthy();
  }));
});
