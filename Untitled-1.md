https://api.us-2.crowdstrike.com/api2/alerts/queries/alerts/v2?filter=product

:['epp']
%3A%5B%27epp%27%5D

&limit=20
&offset=0
&sort=created_timestamp|desc
&include_hidden=false


<!-- tag -->
https://falcon.us-2.crowdstrike.com/api2/alerts/queries/alerts/v2?
filter=
tags%3A%27true_positive%27%2Bproduct
%3A%5B%27epp%27%5D
&limit=20&offset=0&sort=created_timestamp|desc&include_hidden=false

<!-- tag and severity 3等級-->
https://falcon.us-2.crowdstrike.com/api2/alerts/queries/alerts/v2?
filter=((severity%3A%3E%3D80%2Bseverity%3A%3C101)%2C(severity%3A%3E%3D60%2Bseverity%3A%3C80)%2C(severity%3A%3E%3D40%2Bseverity%3A%3C60))%2B
tags%3A%27true_positive%27%2Bproduct
%3A%5B%27epp%27%5D
&limit=20&offset=0
&sort=created_timestamp|desc
&include_hidden=false

<!--  -->
https://falcon.us-2.crowdstrike.com/api2/chat/entities/guided-response-states/v2?ids=8eaacdee617e4fe4bfd3ef08962f5a49:ind:b6bf02454a9c422599c3e9e151fa18c4:1169925403330-10512-165303056


https://api.us-2.crowdstrike.com/api2/alerts/entities/alerts/v2?

include_hidden=false

payload 
{composite_ids: 
    [
    
    
    
    
    
    ]
}











host  get
取得下面那個的payload
aid:'a1154f23f2eb4bf19a0ef9a7da3fb4c5'

https://falcon.us-2.crowdstrike.com/api2/discover/queries/hosts/v1?limit=1&sort=last_seen_timestamp.desc&filter=aid%3A%27a1154f23f2eb4bf19a0ef9a7da3fb4c5%27



host

get 
https://falcon.us-2.crowdstrike.com/api2/discover/entities/hosts/v1?ids=8eaacdee617e4fe4bfd3ef08962f5a49_ASBFS8ioZ_oHIXa2CL8_8RR8WsoT9Vg1t6a21UMRwWFaXr2QeG6fxEPC



https://falcon.us-2.crowdstrike.com/api2/alerts/queries/alerts/v2?filter=product%3A%27epp%27%2Baggregate_id%3A%27aggind%3Aa1154f23f2eb4bf19a0ef9a7da3fb4c5%3A244814298304%27%2Bcomposite_id%3A!%278eaacdee617e4fe4bfd3ef08962f5a49%3Aind%3Aa1154f23f2eb4bf19a0ef9a7da3fb4c5%3A72432648630467-10512-216069392%27&limit=20&offset=0&include_hidden=false

ids 





https://falcon.us-2.crowdstrike.com/api2/alerts/entities/alerts/v2?include_hidden=false


payload ids 


