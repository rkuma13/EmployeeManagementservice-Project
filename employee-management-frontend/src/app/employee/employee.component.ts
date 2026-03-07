import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { EmployeeService } from '../employee.service';

@Component({
  selector: 'app-employee',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './employee.component.html'
})
export class EmployeeComponent implements OnInit {

  employees:any[] = [];

  emp:any = {
    name:'',
    department:'',
    yearlyCTC:0
  };

  constructor(private service:EmployeeService){}

  ngOnInit(){
    this.load();
  }

  load(){
    this.service.getAll().subscribe((data:any)=>{
      this.employees=data;
    });
  }

  save(){
    this.service.save(this.emp).subscribe(()=>{
      this.emp={name:'',department:'',yearlyCTC:0};
      this.load();
    });
  }

}