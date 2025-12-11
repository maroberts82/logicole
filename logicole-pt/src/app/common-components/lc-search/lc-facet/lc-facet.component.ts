import {Component, EventEmitter, Input, OnInit, Output} from '@angular/core';
import {FacetConfiguration} from '../../../models/facet-configuration.model';
import {FacetOption} from '../../../models/facet-option.model';
import {SearchConstants} from '@lc-constants/*';

@Component({
  selector: 'lc-facet',
  templateUrl: './lc-facet.component.html',
  styleUrls: ['./lc-facet.component.scss']
})
export class LcFacetComponent implements OnInit {

  @Input() public configuration: FacetConfiguration;
  @Output() public optionClicked: EventEmitter<FacetOption> = new EventEmitter<FacetOption>();
  @Output() public optionsCleared: EventEmitter<Array<FacetOption>> = new EventEmitter<Array<FacetOption>>();

  public facetId: string;
  public facetHeadingId: string;
  public facetBodyId: string;
  public facetDataTarget: string;
  public facetDataParent: string;
  public facetExpanded: boolean = true;

  public facetOptions: Array<FacetOption> = [];
  public aggregations: any;
  public facetOptionsWithNonZeroCounts: Array<FacetOption> = [];

  // used to filter the displayed facet options to only those that match (contain) the text string
  public matchText: string = '';

  // used to calculate the current height of the facet
  public maxInitialFacetOptions: number = 25;
  public heightPerFacetOptionDisplayed: number = 28;
  public maxFacetOptionsDisplayed: number = 10;
  public facetOptionsDisplayed: number = this.maxFacetOptionsDisplayed;
  public facetOptionMaxStringLength: number = 50;
  public height: number;
  public showLoadAllOptions: boolean = false;

  public haveFacetOptionCountsBeenUpdated: boolean;

  constructor() {
  }

  public static convertOwnershipStringToCodeString(ownershipCode: string): string {
    let returnString: string = '0';
    if (ownershipCode === 'ORGANIZATIONAL') {
      returnString = '1';
    } else if (ownershipCode === 'OPERATING LEASED') {
      returnString = '2';
    } else if (ownershipCode === 'OTHER GOV. OWNED') {
      returnString = '3';
    } else if (ownershipCode === 'NON-GOV. OWNED') {
      returnString = '4';
    } else if (ownershipCode === 'CAPITAL LEASED') {
      returnString = '5';
    } else {
      returnString = '1';
    }
    return returnString;
  }

  public ngOnInit(): void {
    this.facetId = 'facet' + this.configuration.aggregationIdentifier;
    this.facetHeadingId = 'facetHeading' + this.facetId;
    this.facetBodyId = 'facetBody' + this.facetId;
    this.facetDataTarget = '#' + this.facetBodyId;
    this.facetDataParent = '#' + this.facetId;
  }

  public toggleFacet(): void {
    this.facetExpanded = !this.facetExpanded;
  }

  public buildFilters(): any {
    const fieldValues: any[] = [];
    this.facetOptions.filter(option => option.selected).forEach(selectedOption => {
      let value;
      if (this.configuration.aggregationIdentifier === 'ownership') {
        value = LcFacetComponent.convertOwnershipStringToCodeString(selectedOption.value);
      } else {
        value = (selectedOption.value === SearchConstants.NO_VALUE) ? '' : selectedOption.value;
      }
      const fieldValue: any = {
        field: this.configuration.elasticSearchFieldName,
        value: value
      };
      fieldValues.push(fieldValue);
    });

    return {
      operator: 'or',
      fieldValues: fieldValues
    };
  }

  private calculateHeight(): void {
    this.determineFacetOptionsWithNonZeroCounts();
    if (this.facetOptionsWithNonZeroCounts.length >= this.maxFacetOptionsDisplayed) {
      this.facetOptionsDisplayed = this.maxFacetOptionsDisplayed;
    } else {
      this.facetOptionsDisplayed = this.facetOptionsWithNonZeroCounts.length;
      for (let i: number = 0; i < this.facetOptionsWithNonZeroCounts.length; i++) {
        if (this.facetOptionsWithNonZeroCounts[i].value.length > this.facetOptionMaxStringLength) {
          this.facetOptionsDisplayed += 1;
        }
      }
    }
    this.height = this.facetOptionsDisplayed * this.heightPerFacetOptionDisplayed;
  }

  public setFacetOptionSelected(newFacetOption: FacetOption) {
    this.facetOptions.filter(facetOption => facetOption.value === newFacetOption.value).forEach(facetOption => {
      facetOption.selected = newFacetOption.selected;
    });
  }

  public resetFacet(): Array<FacetOption> {
    this.matchText = '';
    this.haveFacetOptionCountsBeenUpdated = false;
    const facetOptionsCleared: Array<FacetOption> = [];
    this.facetOptions.filter(facetOption => facetOption.selected).forEach(facetOption => {
      facetOption.selected = false;
      facetOptionsCleared.push(facetOption);
    });
    return facetOptionsCleared;
  }

  public clearSelectedFacetOptions(): void {
    const facetOptionsCleared = this.resetFacet();
    this.optionsCleared.emit(facetOptionsCleared);
  }

  public clearSelectedFacetOption(selectedOption): void {
    this.facetOptions.filter(option => option.value === selectedOption.value).forEach(option => {
      option.selected = false;
    });
  }

  private determineFacetOptionsWithNonZeroCounts(): void {
    this.facetOptionsWithNonZeroCounts = this.facetOptions.filter(option => option.count);
  }

  public isAnOptionSelected(): boolean {
    return this.facetOptions.filter(option => option.selected).length > 0;
  }

  private populate(abiAggregations: any): void {
    this.facetOptions = [];
    if (abiAggregations && abiAggregations[this.configuration.aggregationIdentifier] && abiAggregations[this.configuration.aggregationIdentifier].buckets) {
      const values = abiAggregations[this.configuration.aggregationIdentifier].buckets;
      const numberOfOptions = (!this.showLoadAllOptions && values.length > this.maxInitialFacetOptions ? this.maxInitialFacetOptions : values.length);
      for (let i = 0; i < numberOfOptions; i++) {
        const option: FacetOption = new FacetOption();
        option.type = this.configuration.displayLabel;
        option.value = (values[i].key === '') ? SearchConstants.NO_VALUE : values[i].key;
        option.count = values[i].doc_count;
        option.selected = false;
        this.facetOptions.push(option);
      }
      this.showLoadAllOptions = !this.showLoadAllOptions && values.length > this.maxInitialFacetOptions;
    }
    this.haveFacetOptionCountsBeenUpdated = false;
    this.calculateHeight();
  }

  public updateExistingFacetOptionCounts(abiAggregations: any): void {
    if (abiAggregations && abiAggregations[this.configuration.aggregationIdentifier] && abiAggregations[this.configuration.aggregationIdentifier].buckets) {
      const values = abiAggregations[this.configuration.aggregationIdentifier].buckets;
      this.facetOptions.forEach(option => option.count = 0);

      // now update the counts for the existing facet options and add any newly found facet options
      values.forEach(value => {
        this.facetOptions.filter(option => option.value === values.key).forEach(option => {
          option.count = value.doc_count;
        });
      });
      this.haveFacetOptionCountsBeenUpdated = true;
    }
  }

  public selectOption(facetOption: FacetOption): void {
    this.optionClicked.emit(facetOption);
  }

  public getOptions() {
    if (this.matchText) {
      return this.getFilteredOptions();
    } else {
      return this.facetOptions;
    }
  }

  public populateFacet(aggregations: any, lastFacetOptionUpdated: FacetOption): void {
    this.aggregations = aggregations;
    // if THIS facet has any facet options selected
    if (this.isAnOptionSelected()) {
      // if the last user facet-effecting action was one that updated a specific facet option
      if (lastFacetOptionUpdated) {
        // if the last facet option that was updated belongs to THIS facet
        if (lastFacetOptionUpdated.type === this.configuration.displayLabel) {
          // if THIS facet has ever had the counts associated with its facet options updated
          if (this.haveFacetOptionCountsBeenUpdated) {
            // since we've already updated this facet's option counts once (probably due the fact
            // that another facet was interacted with), go ahead and update them again
            this.updateExistingFacetOptionCounts(aggregations);
          } else {

            // leave the facet options and counts as is - usually you are here when only one facet has
            // been interacted with so far, leave as is so the user sees the original facet options and
            // counts that were generated just using the user input search string
          }
          // the last facet option that was updated belongs to a different facet
        } else {
          // update THIS facet's existing facet options with new counts
          this.updateExistingFacetOptionCounts(aggregations);
        }
        // the last user facet-effecting action was a Clear All or something that didn't effect a specific facet
      } else {
        // update THIS facet's existing facet options with new counts
        this.updateExistingFacetOptionCounts(aggregations);
      }
      // THIS facet has no facet options currently selected
    } else {
      // reinitialize THIS facet's options and counts with the latest aggregation results
      this.populate(aggregations);
    }
    this.determineFacetOptionsWithNonZeroCounts();
  }

  private getFilteredOptions() {
    return this.facetOptions.filter(option => option.value.toUpperCase().includes(this.matchText.toUpperCase()));
  }

  public loadAllOptions(): void {
    this.populate(this.aggregations);
  }

  public trackByValue(index: number, option: FacetOption) {
    return option.value;
  }

}
