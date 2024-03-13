export function formatTime(date) {  
  const year = date.getFullYear();  
  const month = ('0' + (date.getMonth() + 1)).slice(-2); // 月份从0开始，所以需要+1  
  const day = ('0' + date.getDate()).slice(-2);  
  const hours = ('0' + date.getHours()).slice(-2);  
  const minutes = ('0' + date.getMinutes()).slice(-2);  
  return `${month}-${day} ${hours}:${minutes}`;  
}

export function parseDate(dateString) {  
  const parts = dateString.split(' ');  
  const dateParts = parts[0].split('-');  
  const timeParts = parts[1].split(':');  
  
  const year = parseInt(dateParts[0], 10);  
  const month = parseInt(dateParts[1], 10) - 1; // 注意：月份是从0开始的  
  const day = parseInt(dateParts[2], 10);  
  const hours = parseInt(timeParts[0], 10);  
  const minutes = parseInt(timeParts[1], 10);  
  const seconds = parseInt(timeParts[2], 10);  
  
  return new Date(year, month, day, hours, minutes, seconds);  
}