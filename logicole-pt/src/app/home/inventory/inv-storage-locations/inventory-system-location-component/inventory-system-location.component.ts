import { Component, OnInit } from '@angular/core';
import {LocationService} from '../../services/location.service';

@Component({
  selector: 'lc-inventory-system-location-component',
  templateUrl: './inventory-system-location.component.html'
})
export class InventorySystemLocationComponent implements OnInit {

  constructor(public locationService: LocationService) { }

  public ngOnInit() {
  }

}
